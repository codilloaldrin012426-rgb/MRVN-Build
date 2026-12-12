package com.example.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

data class ImportedAssetResult(
    val importedFiles: List<String>,
    val hasIndexHtml: Boolean,
    val totalBytes: Long
)

class HtmlZipProcessor(private val context: Context) {

    fun getAssetsDir(projectId: Long): File {
        val dir = File(context.filesDir, "projects/$projectId/assets")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getSrcRootDir(projectId: Long): File {
        val dir = File(context.filesDir, "projects/$projectId/src")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listAssetFiles(projectId: Long): List<File> {
        val assetsDir = getAssetsDir(projectId)
        return assetsDir.walkTopDown()
            .filter { it.isFile }
            .sortedBy { it.relativeTo(assetsDir).path }
            .toList()
    }

    fun importDocumentUri(projectId: Long, uri: Uri): ImportedAssetResult {
        val assetsDir = getAssetsDir(projectId)
        val fileName = resolveFileName(uri) ?: "imported_${System.currentTimeMillis()}.html"
        val lower = fileName.lowercase()
        val imported = mutableListOf<String>()
        var totalBytes = 0L

        if (lower.endsWith(".zip")) {
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            val cleanEntryName = entry.name.removePrefix("/")
                            val targetFile = File(assetsDir, cleanEntryName)
                            val canonicalAssets = assetsDir.canonicalPath
                            val canonicalTarget = targetFile.canonicalPath
                            if (canonicalTarget.startsWith(canonicalAssets + File.separator)) {
                                targetFile.parentFile?.mkdirs()
                                FileOutputStream(targetFile).use { out ->
                                    val buffer = ByteArray(8192)
                                    var len: Int
                                    while (zip.read(buffer).also { len = it } > 0) {
                                        out.write(buffer, 0, len)
                                        totalBytes += len
                                    }
                                }
                                imported.add(targetFile.relativeTo(assetsDir).path)
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }
            // If zip extracted inside a single top-level subfolder without root index.html, promote index.html wrapper if needed
            val rootIndex = File(assetsDir, "index.html")
            if (!rootIndex.exists()) {
                val nestedIndex = assetsDir.walkTopDown().firstOrNull {
                    it.isFile && it.name.equals("index.html", ignoreCase = true)
                }
                if (nestedIndex != null) {
                    val rel = nestedIndex.relativeTo(assetsDir).path.replace("\\", "/")
                    rootIndex.writeText(
                        """<!DOCTYPE html><html><head><meta http-equiv="refresh" content="0; url=$rel"></head><body></body></html>"""
                    )
                    imported.add("index.html")
                }
            }
        } else {
            val sanitizedName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(assetsDir, sanitizedName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { out ->
                    totalBytes += input.copyTo(out)
                }
            }
            imported.add(sanitizedName)
            if (lower.endsWith(".html") || lower.endsWith(".htm")) {
                val indexFile = File(assetsDir, "index.html")
                if (!indexFile.exists() || sanitizedName.equals("index.html", ignoreCase = true)) {
                    target.copyTo(indexFile, overwrite = true)
                    if ("index.html" !in imported) imported.add("index.html")
                }
            }
        }

        val hasIndex = File(assetsDir, "index.html").exists()
        return ImportedAssetResult(
            importedFiles = imported.distinct(),
            hasIndexHtml = hasIndex,
            totalBytes = totalBytes
        )
    }

    private fun resolveFileName(uri: Uri): String? {
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    return cursor.getString(idx)
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }
}
