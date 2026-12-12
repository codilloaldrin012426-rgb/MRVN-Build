package com.example.engine

import android.util.Base64
import com.example.data.model.GitHubArtifactInfo
import com.example.data.model.GitHubBuildRunState
import com.example.data.model.GitHubConfig
import com.example.data.model.GitHubJobStep
import com.example.data.model.ProjectConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

data class VerifiedApkDownload(
    val apkFile: File,
    val sizeBytes: Long,
    val sha256Checksum: String,
    val hasClassesDex: Boolean,
    val hasAndroidManifest: Boolean,
    val hasResourcesArsc: Boolean
)

class GitHubActionsClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun buildRequest(url: String, token: String): Request.Builder {
        return Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("Authorization", "Bearer $token")
    }

    suspend fun verifyRepoAccess(gh: GitHubConfig): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(gh.isConfigured) { "GitHub owner, repo, and Personal Access Token are required." }
            val url = "https://api.github.com/repos/${gh.owner}/${gh.repo}"
            client.newCall(buildRequest(url, gh.personalAccessToken).get().build()).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val msg = runCatching { JSONObject(body).optString("message") }.getOrDefault("")
                    error("GitHub API ${resp.code}: ${msg.ifBlank { resp.message }}")
                }
                val json = JSONObject(body)
                "Connected to ${json.optString("full_name")} (default branch: ${json.optString("default_branch")})"
            }
        }
    }

    suspend fun pushProjectAndDispatchBuild(
        gh: GitHubConfig,
        gradleProjectDir: File,
        project: ProjectConfig
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(gh.isConfigured) { "Configure GitHub Owner, Repo, and PAT first." }
            val baseApi = "https://api.github.com/repos/${gh.owner}/${gh.repo}"
            val branch = gh.branch.ifBlank { "main" }

            // 1. Get HEAD ref commit SHA
            val headCommitSha = client.newCall(
                buildRequest("$baseApi/git/ref/heads/$branch", gh.personalAccessToken).get().build()
            ).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Branch '$branch' not found (${resp.code}): $body")
                JSONObject(body).getJSONObject("object").getString("sha")
            }

            // 2. Get base commit's tree SHA
            val baseTreeSha = client.newCall(
                buildRequest("$baseApi/git/commits/$headCommitSha", gh.personalAccessToken).get().build()
            ).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Failed reading base commit (${resp.code})")
                JSONObject(body).getJSONObject("tree").getString("sha")
            }

            // 3. Upload blobs for every real project file
            val treeArray = JSONArray()
            val files = gradleProjectDir.walkTopDown().filter { it.isFile }.toList()
            require(files.isNotEmpty()) { "Generated Gradle project has no files." }

            for (file in files) {
                val relPath = file.relativeTo(gradleProjectDir).path.replace("\\", "/")
                val b64 = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                val blobReqJson = JSONObject()
                    .put("content", b64)
                    .put("encoding", "base64")
                val blobSha = client.newCall(
                    buildRequest("$baseApi/git/blobs", gh.personalAccessToken)
                        .post(blobReqJson.toString().toRequestBody(jsonMediaType))
                        .build()
                ).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) error("Blob upload failed for $relPath (${resp.code}): $body")
                    JSONObject(body).getString("sha")
                }

                treeArray.put(
                    JSONObject()
                        .put("path", relPath)
                        .put("mode", "100644")
                        .put("type", "blob")
                        .put("sha", blobSha)
                )
            }

            // 4. Create new Git tree
            val treeReq = JSONObject()
                .put("base_tree", baseTreeSha)
                .put("tree", treeArray)
            val newTreeSha = client.newCall(
                buildRequest("$baseApi/git/trees", gh.personalAccessToken)
                    .post(treeReq.toString().toRequestBody(jsonMediaType))
                    .build()
            ).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Tree creation failed (${resp.code}): $body")
                JSONObject(body).getString("sha")
            }

            // 5. Create commit
            val commitMsg = "MRVN Builder: ${project.appName} (${project.packageName} v${project.versionName})"
            val commitReq = JSONObject()
                .put("message", commitMsg)
                .put("tree", newTreeSha)
                .put("parents", JSONArray().put(headCommitSha))
            val newCommitSha = client.newCall(
                buildRequest("$baseApi/git/commits", gh.personalAccessToken)
                    .post(commitReq.toString().toRequestBody(jsonMediaType))
                    .build()
            ).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Commit creation failed (${resp.code}): $body")
                JSONObject(body).getString("sha")
            }

            // 6. Update branch reference
            val refReq = JSONObject().put("sha", newCommitSha)
            client.newCall(
                buildRequest("$baseApi/git/refs/heads/$branch", gh.personalAccessToken)
                    .patch(refReq.toString().toRequestBody(jsonMediaType))
                    .build()
            ).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Failed updating branch ref (${resp.code}): $body")
            }

            // 7. Dispatch workflow_dispatch on build-apk.yml with project inputs
            val workflow = gh.workflowFile.ifBlank { "build-apk.yml" }
            val webUrl = if (project.webSourceMode == com.example.data.model.WebSourceMode.LOCAL_HTML_ZIP) {
                "file:///android_asset/index.html"
            } else {
                project.websiteUrl.ifBlank { "https://example.com" }
            }
            val safeArtifactName = project.appName
                .replace(Regex("[^A-Za-z0-9._-]+"), "-")
                .trim('-')
                .ifBlank { "MRVN-App" }
            val inputsJson = JSONObject()
                .put("project_name", safeArtifactName)
                .put("package_name", project.packageName.ifBlank { "com.mrvn.webviewstarter" })
                .put("version_name", project.versionName.ifBlank { "1.0.0" })
                .put("version_code", project.versionCode.toString())
                .put("app_name", project.appName.ifBlank { "MRVN App" })
                .put("web_url", webUrl)
            val dispatchBody = JSONObject()
                .put("ref", branch)
                .put("inputs", inputsJson)
            client.newCall(
                buildRequest("$baseApi/actions/workflows/$workflow/dispatches", gh.personalAccessToken)
                    .post(dispatchBody.toString().toRequestBody(jsonMediaType))
                    .build()
            ).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    error("Workflow dispatch failed (${resp.code}): $body")
                }
            }

            newCommitSha
        }
    }

    suspend fun fetchLatestRunState(gh: GitHubConfig): Result<GitHubBuildRunState> = withContext(Dispatchers.IO) {
        runCatching {
            require(gh.isConfigured) { "GitHub configuration incomplete." }
            val baseApi = "https://api.github.com/repos/${gh.owner}/${gh.repo}"
            val workflow = gh.workflowFile.ifBlank { "build-apk.yml" }

            // Fetch runs for the build-apk.yml workflow
            val runsUrl = "$baseApi/actions/workflows/$workflow/runs?per_page=1"
            val runObj = client.newCall(
                buildRequest(runsUrl, gh.personalAccessToken).get().build()
            ).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    error("Failed fetching workflow runs (${resp.code}): $body")
                }
                val runs = JSONObject(body).optJSONArray("workflow_runs") ?: JSONArray()
                if (runs.length() == 0) {
                    return@runCatching GitHubBuildRunState(
                        status = "idle",
                        actionMessage = "No GitHub Actions runs found yet for $workflow."
                    )
                }
                runs.getJSONObject(0)
            }

            val runId = runObj.getLong("id")
            val status = runObj.optString("status", "queued")
            val conclusion = if (runObj.isNull("conclusion")) null else runObj.optString("conclusion")
            val htmlUrl = runObj.optString("html_url", "")
            val headSha = runObj.optString("head_sha", "")
            val createdAt = runObj.optString("created_at", "")
            val updatedAt = runObj.optString("updated_at", "")

            // Fetch real jobs and steps
            val steps = mutableListOf<GitHubJobStep>()
            client.newCall(
                buildRequest("$baseApi/actions/runs/$runId/jobs", gh.personalAccessToken).get().build()
            ).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val jobs = JSONObject(body).optJSONArray("jobs") ?: JSONArray()
                    for (j in 0 until jobs.length()) {
                        val job = jobs.getJSONObject(j)
                        val jobSteps = job.optJSONArray("steps") ?: JSONArray()
                        for (s in 0 until jobSteps.length()) {
                            val st = jobSteps.getJSONObject(s)
                            steps.add(
                                GitHubJobStep(
                                    number = st.optInt("number", s + 1),
                                    name = st.optString("name", "Step ${s + 1}"),
                                    status = st.optString("status", "queued"),
                                    conclusion = if (st.isNull("conclusion")) null else st.optString("conclusion")
                                )
                            )
                        }
                    }
                }
            }

            // Fetch real artifacts if completed successfully
            val artifacts = mutableListOf<GitHubArtifactInfo>()
            if (status == "completed" && conclusion == "success") {
                client.newCall(
                    buildRequest("$baseApi/actions/runs/$runId/artifacts", gh.personalAccessToken).get().build()
                ).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        val arr = JSONObject(body).optJSONArray("artifacts") ?: JSONArray()
                        for (i in 0 until arr.length()) {
                            val a = arr.getJSONObject(i)
                            artifacts.add(
                                GitHubArtifactInfo(
                                    id = a.getLong("id"),
                                    name = a.optString("name", "artifact"),
                                    sizeInBytes = a.optLong("size_in_bytes", 0L),
                                    archiveDownloadUrl = a.optString("archive_download_url", "")
                                )
                            )
                        }
                    }
                }
            }

            // Fetch real failure logs if failed
            val errorLogs = if (status == "completed" && conclusion != "success") {
                fetchFailureLogSnippet(baseApi, runId, gh.personalAccessToken)
            } else ""

            GitHubBuildRunState(
                isWorking = false,
                actionMessage = "Run #$runId: $status${if (conclusion != null) " ($conclusion)" else ""}",
                runId = runId,
                status = status,
                conclusion = conclusion,
                htmlUrl = htmlUrl,
                headSha = headSha,
                createdAt = createdAt,
                updatedAt = updatedAt,
                steps = steps,
                artifacts = artifacts,
                errorLogs = errorLogs
            )
        }
    }

    private fun fetchFailureLogSnippet(baseApi: String, runId: Long, token: String): String {
        return runCatching {
            client.newCall(
                buildRequest("$baseApi/actions/runs/$runId/logs", token).get().build()
            ).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return "Unable to download GitHub logs (HTTP ${resp.code}). Open the run URL in browser for details."
                }
                val zipBytes = resp.body?.bytes() ?: return "Empty log archive."
                val lines = mutableListOf<String>()
                ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory && entry.name.endsWith(".txt")) {
                            val text = zis.bufferedReader().readText()
                            val errorLines = text.lineSequence().filter { line ->
                                line.contains("ERROR", ignoreCase = true) ||
                                    line.contains("FAILED", ignoreCase = true) ||
                                    line.contains("Exception", ignoreCase = true) ||
                                    line.contains("e: ") ||
                                    line.contains("Execution failed", ignoreCase = true)
                            }.take(40).toList()
                            if (errorLines.isNotEmpty()) {
                                lines.add("=== ${entry.name} ===")
                                lines.addAll(errorLines)
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
                if (lines.isEmpty()) {
                    "Build failed on GitHub Actions. Open the workflow run URL for full Gradle output."
                } else {
                    lines.take(80).joinToString("\n")
                }
            }
        }.getOrElse { "Error fetching logs: ${it.localizedMessage}" }
    }

    suspend fun downloadAndVerifyApkArtifact(
        gh: GitHubConfig,
        artifact: GitHubArtifactInfo,
        destDir: File,
        appName: String
    ): Result<VerifiedApkDownload> = withContext(Dispatchers.IO) {
        runCatching {
            if (!destDir.exists()) destDir.mkdirs()
            val safeName = appName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "app" }
            val tempZip = File(destDir, "artifact_${artifact.id}.zip")
            val downloadUrl = artifact.archiveDownloadUrl.ifBlank {
                "https://api.github.com/repos/${gh.owner}/${gh.repo}/actions/artifacts/${artifact.id}/zip"
            }

            client.newCall(
                buildRequest(downloadUrl, gh.personalAccessToken).get().build()
            ).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("Artifact download failed (HTTP ${resp.code})")
                }
                val body = resp.body ?: error("Empty artifact response")
                FileOutputStream(tempZip).use { out ->
                    body.byteStream().use { input ->
                        input.copyTo(out)
                    }
                }
            }

            // Extract .apk from GitHub Actions artifact ZIP
            var extractedApk: File? = null
            ZipFile(tempZip).use { zip ->
                val apkEntry = zip.entries().asSequence().firstOrNull {
                    !it.isDirectory && it.name.endsWith(".apk", ignoreCase = true)
                } ?: error("Downloaded artifact ZIP does not contain an .apk file.")

                val targetApk = File(destDir, "${safeName}_github_${artifact.id}.apk")
                zip.getInputStream(apkEntry).use { input ->
                    FileOutputStream(targetApk).use { out ->
                        input.copyTo(out)
                    }
                }
                extractedApk = targetApk
            }
            tempZip.delete()

            val apkFile = extractedApk ?: error("APK extraction failed.")

            // Strictly verify real APK contents: classes*.dex, AndroidManifest.xml, resources.arsc
            var hasDex = false
            var hasManifest = false
            var hasResources = false
            ZipFile(apkFile).use { apkZip ->
                val entries = apkZip.entries().asSequence().map { it.name }.toList()
                hasDex = entries.any { it.matches(Regex("classes\\d*\\.dex")) }
                hasManifest = entries.contains("AndroidManifest.xml")
                hasResources = entries.contains("resources.arsc")
            }

            require(hasDex && hasManifest && hasResources) {
                "Invalid APK structure (dex=$hasDex, manifest=$hasManifest, resources=$hasResources)"
            }

            val digest = MessageDigest.getInstance("SHA-256")
            apkFile.inputStream().use { input ->
                val buf = ByteArray(16384)
                var read: Int
                while (input.read(buf).also { read = it } > 0) {
                    digest.update(buf, 0, read)
                }
            }
            val sha256 = digest.digest().joinToString("") { "%02x".format(it) }

            VerifiedApkDownload(
                apkFile = apkFile,
                sizeBytes = apkFile.length(),
                sha256Checksum = sha256,
                hasClassesDex = hasDex,
                hasAndroidManifest = hasManifest,
                hasResourcesArsc = hasResources
            )
        }
    }
}
