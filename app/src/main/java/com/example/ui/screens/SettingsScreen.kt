package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BuilderPreferences
import com.example.data.model.GitHubConfig
import com.example.data.model.KeystoreInfo
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.theme.MrvnAmber
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnPurpleBright
import com.example.ui.theme.MrvnRose
import kotlinx.coroutines.delay
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val MAX_PIN_ATTEMPTS = 3
private const val LOCKOUT_DURATION_MS = 60_000L

private class OwnerPinVault(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "mrvn_owner_encrypted_prefs",
        Context.MODE_PRIVATE
    )
    private val keyAlias = "mrvn_owner_pin_aes_key"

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

    private fun putEncrypted(key: String, plainValue: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ct = Base64.encodeToString(
            cipher.doFinal(plainValue.toByteArray(StandardCharsets.UTF_8)),
            Base64.NO_WRAP
        )
        prefs.edit().putString(key, "$iv:$ct").apply()
    }

    private fun getDecrypted(key: String): String? {
        val raw = prefs.getString(key, null) ?: return null
        val parts = raw.split(':', limit = 2)
        if (parts.size != 2) return null
        return runCatching {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ct = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), StandardCharsets.UTF_8)
        }.getOrNull()
    }

    private fun sha256Hex(saltHex: String, pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$saltHex:$pin".toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun hasOwnerPin(): Boolean {
        return !getDecrypted("owner_pin_hash").isNullOrBlank() &&
            !getDecrypted("owner_pin_salt").isNullOrBlank()
    }

    fun saveOwnerPin(pin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        val hashHex = sha256Hex(saltHex, pin)
        putEncrypted("owner_pin_salt", saltHex)
        putEncrypted("owner_pin_hash", hashHex)
        putEncrypted("failed_attempts", "0")
        putEncrypted("lockout_until_ms", "0")
    }

    fun verifyPin(pin: String): Boolean {
        val saltHex = getDecrypted("owner_pin_salt") ?: return false
        val storedHash = getDecrypted("owner_pin_hash") ?: return false
        val candidateHash = sha256Hex(saltHex, pin)
        return MessageDigest.isEqual(
            storedHash.toByteArray(StandardCharsets.UTF_8),
            candidateHash.toByteArray(StandardCharsets.UTF_8)
        )
    }

    fun getFailedAttempts(): Int = getDecrypted("failed_attempts")?.toIntOrNull() ?: 0

    fun setFailedAttempts(count: Int) {
        putEncrypted("failed_attempts", count.toString())
    }

    fun getLockoutUntilMs(): Long = getDecrypted("lockout_until_ms")?.toLongOrNull() ?: 0L

    fun setLockoutUntilMs(timestampMs: Long) {
        putEncrypted("lockout_until_ms", timestampMs.toString())
    }
}

@Composable
fun SettingsScreen(
    preferences: BuilderPreferences,
    keystoreInfo: KeystoreInfo?,
    gitHubConfig: GitHubConfig,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onToggleSignRelease: (Boolean) -> Unit,
    onSaveGitHubConfig: (GitHubConfig) -> Unit,
    onRegenerateKeystore: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vault = remember(context) { OwnerPinVault(context) }

    var hasOwnerPin by remember { mutableStateOf(vault.hasOwnerPin()) }
    var isOwnerUnlocked by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(vault.getFailedAttempts()) }
    var lockoutUntilMs by remember { mutableLongStateOf(vault.getLockoutUntilMs()) }
    var remainingLockSeconds by remember { mutableIntStateOf(0) }

    // First-run Owner PIN setup fields
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var setupError by remember { mutableStateOf<String?>(null) }

    // Unlock verification fields
    var verifyPinInput by remember { mutableStateOf("") }
    var verifyError by remember { mutableStateOf<String?>(null) }

    // Regenerate confirmation dialog ("YES" check)
    var showRegenerateConfirmDialog by remember { mutableStateOf(false) }
    var confirmYesInput by remember { mutableStateOf("") }

    // GitHub Actions settings fields
    var ghOwner by remember(gitHubConfig.owner) { mutableStateOf(gitHubConfig.owner) }
    var ghRepo by remember(gitHubConfig.repo) { mutableStateOf(gitHubConfig.repo) }
    var ghBranch by remember(gitHubConfig.branch) { mutableStateOf(gitHubConfig.branch) }
    var ghWorkflow by remember(gitHubConfig.workflowFile) { mutableStateOf(gitHubConfig.workflowFile) }
    var ghPat by remember(gitHubConfig.personalAccessToken) { mutableStateOf(gitHubConfig.personalAccessToken) }

    LaunchedEffect(lockoutUntilMs) {
        while (lockoutUntilMs > 0L) {
            val remainingMs = lockoutUntilMs - System.currentTimeMillis()
            if (remainingMs <= 0L) {
                remainingLockSeconds = 0
                lockoutUntilMs = 0L
                failedAttempts = 0
                vault.setLockoutUntilMs(0L)
                vault.setFailedAttempts(0)
                verifyError = null
                break
            } else {
                remainingLockSeconds = ((remainingMs + 999L) / 1000L).toInt()
                delay(500L)
            }
        }
        if (lockoutUntilMs <= 0L) {
            remainingLockSeconds = 0
        }
    }

    val isSettingsLocked = remainingLockSeconds > 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Studio Settings", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Configure builder appearance, GitHub Actions CI credentials, and protected RSA signing keys.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isSettingsLocked) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MrvnRose.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MrvnRose.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("settings_lockout_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MrvnRose, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Settings Locked (${remainingLockSeconds}s remaining)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MrvnRose
                            )
                            Text(
                                "3 incorrect Owner PIN attempts detected. Controls will unlock after 1 minute.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (!hasOwnerPin) {
            item {
                MrvnSurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Set Owner PIN (Required)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Create your Owner PIN to protect Keystore regeneration. Saved securely as a salted SHA-256 hash inside Encrypted SharedPreferences.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { raw ->
                            newPin = raw.filter(Char::isDigit).take(8)
                            setupError = null
                        },
                        label = { Text("New Owner PIN (4–8 digits)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        enabled = !isSettingsLocked,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("setup_owner_pin_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { raw ->
                            confirmPin = raw.filter(Char::isDigit).take(8)
                            setupError = null
                        },
                        label = { Text("Confirm Owner PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        enabled = !isSettingsLocked,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("confirm_owner_pin_input")
                    )
                    if (setupError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(setupError!!, style = MaterialTheme.typography.labelSmall, color = MrvnRose)
                    }
                    Spacer(Modifier.height(12.dp))
                    MrvnGradientButton(
                        text = "Save Owner PIN",
                        icon = Icons.Filled.Lock,
                        enabled = !isSettingsLocked,
                        onClick = {
                            when {
                                newPin.length < 4 -> setupError = "PIN must be at least 4 digits."
                                newPin != confirmPin -> setupError = "PINs do not match."
                                else -> {
                                    vault.saveOwnerPin(newPin)
                                    newPin = ""
                                    confirmPin = ""
                                    setupError = null
                                    hasOwnerPin = true
                                    isOwnerUnlocked = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_owner_pin_btn"
                    )
                }
            }
        }

        // GitHub Actions Repository & Encrypted PAT Settings
        item {
            MrvnSurfaceCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Cloud, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("GitHub Actions Build Server", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "APKs are compiled exclusively on GitHub Actions using ./gradlew assembleRelease. Your token is stored encrypted in AndroidKeyStore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ghOwner,
                    onValueChange = { ghOwner = it },
                    label = { Text("GitHub Owner") },
                    singleLine = true,
                    enabled = !isSettingsLocked,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ghRepo,
                    onValueChange = { ghRepo = it },
                    label = { Text("Repository Name") },
                    singleLine = true,
                    enabled = !isSettingsLocked,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = ghBranch,
                        onValueChange = { ghBranch = it },
                        label = { Text("Branch") },
                        singleLine = true,
                        enabled = !isSettingsLocked,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ghWorkflow,
                        onValueChange = { ghWorkflow = it },
                        label = { Text("Workflow File") },
                        singleLine = true,
                        enabled = !isSettingsLocked,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ghPat,
                    onValueChange = { ghPat = it },
                    label = { Text("GitHub Personal Access Token") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !isSettingsLocked,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(
                    enabled = !isSettingsLocked,
                    onClick = {
                        onSaveGitHubConfig(
                            GitHubConfig(
                                owner = ghOwner.trim(),
                                repo = ghRepo.trim(),
                                branch = ghBranch.trim().ifBlank { "main" },
                                workflowFile = ghWorkflow.trim().ifBlank { "build-apk.yml" },
                                personalAccessToken = ghPat.trim()
                            )
                        )
                    }
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save & Test GitHub Connection")
                }
            }
        }

        // Studio Preferences
        item {
            MrvnSurfaceCard {
                Text("Appearance & IDE", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))

                SettingToggleRow(
                    title = "Dark Mode UI",
                    subtitle = "Use MRVN cosmic purple-blue dark interface",
                    checked = preferences.builderDarkTheme,
                    enabled = !isSettingsLocked,
                    onCheckedChange = onToggleDarkTheme,
                    testTag = "settings_dark_mode_switch"
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SettingToggleRow(
                    title = "Code Editor Auto-Save",
                    subtitle = "Automatically write Kotlin, XML & HTML edits",
                    checked = preferences.codeEditorAutoSave,
                    enabled = !isSettingsLocked,
                    onCheckedChange = onToggleAutoSave,
                    testTag = "settings_autosave_switch"
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SettingToggleRow(
                    title = "Auto-Sign Release APKs",
                    subtitle = "Use GitHub Secrets release keystore in assembleRelease",
                    checked = preferences.defaultSignReleaseApk,
                    enabled = !isSettingsLocked,
                    onCheckedChange = onToggleSignRelease,
                    testTag = "settings_sign_switch"
                )
            }
        }

        // Keystore Manager with Owner Protection
        item {
            MrvnSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Auto-Generated Keystore (Debug + Release)", style = MaterialTheme.typography.titleMedium)
                    }
                    Surface(
                        color = if (isOwnerUnlocked) MrvnEmerald.copy(alpha = 0.16f) else MrvnPurple.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (isOwnerUnlocked) "Unlocked" else "Protected",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOwnerUnlocked) MrvnEmerald else MrvnCyan
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                if (keystoreInfo != null) {
                    Text("Debug Alias: ${keystoreInfo.debugAlias}", style = MaterialTheme.typography.labelSmall)
                    Text("Release Alias: ${keystoreInfo.releaseAlias}", style = MaterialTheme.typography.labelSmall)
                    Text("Algorithm: ${keystoreInfo.algorithm}", style = MaterialTheme.typography.labelSmall, color = MrvnCyan)
                    Spacer(Modifier.height(6.dp))

                    DisableSelection {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("SHA-256 Fingerprint:", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.width(6.dp))
                                Text("Read-Only", style = MaterialTheme.typography.labelSmall, color = MrvnAmber)
                            }
                            Text(
                                text = keystoreInfo.sha256Fingerprint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("SHA-1 Fingerprint:", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.width(6.dp))
                                Text("Read-Only", style = MaterialTheme.typography.labelSmall, color = MrvnAmber)
                            }
                            Text(
                                text = keystoreInfo.sha1Fingerprint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))

                when {
                    !hasOwnerPin -> {
                        Text(
                            "Set your Owner PIN above first to unlock Keystore Regeneration.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MrvnAmber
                        )
                    }

                    !isOwnerUnlocked -> {
                        Text("Owner Verification Required", style = MaterialTheme.typography.titleSmall, color = MrvnCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Enter your Owner PIN to reveal the Regenerate Keystore control.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = verifyPinInput,
                            onValueChange = { raw ->
                                verifyPinInput = raw.filter(Char::isDigit).take(8)
                                verifyError = null
                            },
                            label = { Text("Owner PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            enabled = !isSettingsLocked,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("verify_owner_pin_input")
                        )
                        if (verifyError != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(verifyError!!, style = MaterialTheme.typography.labelSmall, color = MrvnRose)
                        }
                        Spacer(Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = {
                                if (vault.verifyPin(verifyPinInput)) {
                                    verifyPinInput = ""
                                    verifyError = null
                                    failedAttempts = 0
                                    vault.setFailedAttempts(0)
                                    isOwnerUnlocked = true
                                } else {
                                    verifyPinInput = ""
                                    val nextFails = failedAttempts + 1
                                    failedAttempts = nextFails
                                    vault.setFailedAttempts(nextFails)
                                    if (nextFails >= MAX_PIN_ATTEMPTS) {
                                        val until = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                                        lockoutUntilMs = until
                                        vault.setLockoutUntilMs(until)
                                        verifyError = "Locked for 1 minute after 3 wrong attempts."
                                    } else {
                                        val left = MAX_PIN_ATTEMPTS - nextFails
                                        verifyError = "Incorrect PIN. $left attempt(s) left before 1-minute lock."
                                    }
                                }
                            },
                            enabled = !isSettingsLocked && verifyPinInput.length >= 4,
                            modifier = Modifier.testTag("unlock_keystore_btn")
                        ) {
                            Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Verify Owner PIN")
                        }
                    }

                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    confirmYesInput = ""
                                    showRegenerateConfirmDialog = true
                                },
                                enabled = !isSettingsLocked,
                                modifier = Modifier.testTag("regenerate_keystore_btn")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Regenerate Keystore Pair")
                            }
                            OutlinedButton(
                                onClick = { isOwnerUnlocked = false },
                                enabled = !isSettingsLocked
                            ) {
                                Text("Lock")
                            }
                        }
                    }
                }
            }
        }

        // Developer & About Footer
        item {
            MrvnSurfaceCard(onClick = if (!isSettingsLocked) onOpenAbout else null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.img_dev_avatar),
                        contentDescription = "MRVN AI Developer",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("About MRVN AI", style = MaterialTheme.typography.titleMedium, color = MrvnCyan)
                        Text("Developer: Marvin Codillo", style = MaterialTheme.typography.bodyMedium)
                        Text("marvincodillo207@gmail.com", style = MaterialTheme.typography.labelSmall, color = MrvnPurpleBright)
                    }
                }
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
                    enabled = !isSettingsLocked,
                    onClick = {
                        runCatching {
                            val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:marvincodillo207@gmail.com"))
                            context.startActivity(mail)
                        }
                    }
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Contact Developer")
                }
            }
        }
    }

    if (showRegenerateConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                showRegenerateConfirmDialog = false
                confirmYesInput = ""
            },
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MrvnAmber, modifier = Modifier.size(32.dp))
            },
            title = { Text("Confirm Keystore Regeneration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Regenerating creates new Debug and Release RSA-2048 keys. Future builds using this keystore will use the new signature.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Type YES below to confirm:", style = MaterialTheme.typography.labelLarge, color = MrvnCyan)
                    OutlinedTextField(
                        value = confirmYesInput,
                        onValueChange = { confirmYesInput = it },
                        label = { Text("Type YES") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("confirm_yes_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRegenerateConfirmDialog = false
                        confirmYesInput = ""
                        isOwnerUnlocked = false
                        onRegenerateKeystore()
                    },
                    enabled = confirmYesInput.trim() == "YES",
                    colors = ButtonDefaults.buttonColors(containerColor = MrvnRose, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_regenerate_yes_btn")
                ) {
                    Text("Confirm Regenerate")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRegenerateConfirmDialog = false
                        confirmYesInput = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
