package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.data.model.GitHubConfig
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class GitHubSecurePrefs(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "mrvn_github_encrypted_prefs",
        Context.MODE_PRIVATE
    )
    private val keyAlias = "mrvn_github_pat_aes_key"

    private fun getOrCreateAesKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun putEncrypted(key: String, value: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ct = Base64.encodeToString(
            cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8)),
            Base64.NO_WRAP
        )
        prefs.edit().putString(key, "$iv:$ct").apply()
    }

    private fun getDecrypted(key: String): String {
        val raw = prefs.getString(key, null) ?: return ""
        val parts = raw.split(':', limit = 2)
        if (parts.size != 2) return ""
        return runCatching {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ct = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), StandardCharsets.UTF_8)
        }.getOrDefault("")
    }

    fun loadConfig(): GitHubConfig {
        return GitHubConfig(
            owner = prefs.getString("gh_owner", "") ?: "",
            repo = prefs.getString("gh_repo", "") ?: "",
            branch = prefs.getString("gh_branch", "main")?.ifBlank { "main" } ?: "main",
            workflowFile = prefs.getString("gh_workflow", "build-apk.yml")?.ifBlank { "build-apk.yml" } ?: "build-apk.yml",
            personalAccessToken = getDecrypted("gh_pat_enc")
        )
    }

    fun saveConfig(config: GitHubConfig) {
        prefs.edit()
            .putString("gh_owner", config.owner.trim())
            .putString("gh_repo", config.repo.trim())
            .putString("gh_branch", config.branch.trim().ifBlank { "main" })
            .putString("gh_workflow", config.workflowFile.trim().ifBlank { "build-apk.yml" })
            .apply()
        if (config.personalAccessToken.isNotBlank()) {
            putEncrypted("gh_pat_enc", config.personalAccessToken.trim())
        } else {
            prefs.edit().remove("gh_pat_enc").apply()
        }
    }
}
