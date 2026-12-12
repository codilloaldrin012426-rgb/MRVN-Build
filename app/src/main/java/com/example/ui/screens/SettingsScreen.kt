package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BuilderPreferences
import com.example.data.model.KeystoreInfo
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnPurpleBright

@Composable
fun SettingsScreen(
    preferences: BuilderPreferences,
    keystoreInfo: KeystoreInfo?,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onToggleSignRelease: (Boolean) -> Unit,
    onRegenerateKeystore: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Studio Settings", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Configure builder appearance, code editor automation, and RSA signing keys.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                    onCheckedChange = onToggleDarkTheme,
                    testTag = "settings_dark_mode_switch"
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SettingToggleRow(
                    title = "Code Editor Auto-Save",
                    subtitle = "Automatically write Java, XML & HTML edits",
                    checked = preferences.codeEditorAutoSave,
                    onCheckedChange = onToggleAutoSave,
                    testTag = "settings_autosave_switch"
                )
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SettingToggleRow(
                    title = "Auto-Sign Release APKs",
                    subtitle = "Sign output archives with RSA-2048 release key",
                    checked = preferences.defaultSignReleaseApk,
                    onCheckedChange = onToggleSignRelease,
                    testTag = "settings_sign_switch"
                )
            }
        }

        // Keystore Manager
        item {
            MrvnSurfaceCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Auto-Generated Keystore (Debug + Release)", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                if (keystoreInfo != null) {
                    Text("Debug Alias: ${keystoreInfo.debugAlias}", style = MaterialTheme.typography.labelSmall)
                    Text("Release Alias: ${keystoreInfo.releaseAlias}", style = MaterialTheme.typography.labelSmall)
                    Text("Algorithm: ${keystoreInfo.algorithm}", style = MaterialTheme.typography.labelSmall, color = MrvnCyan)
                    Spacer(Modifier.height(6.dp))
                    Text("SHA-256 Fingerprint:", style = MaterialTheme.typography.labelMedium)
                    Text(
                        keystoreInfo.sha256Fingerprint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("SHA-1 Fingerprint:", style = MaterialTheme.typography.labelMedium)
                    Text(
                        keystoreInfo.sha1Fingerprint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = onRegenerateKeystore,
                    modifier = Modifier.testTag("regenerate_keystore_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Regenerate Keystore Pair")
                }
            }
        }

        // Developer & About Footer
        item {
            MrvnSurfaceCard(onClick = onOpenAbout) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.img_dev_avatar),
                        contentDescription = "MRVN AI Developer",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("About MRVN AI", style = MaterialTheme.typography.titleMedium, color = MrvnCyan)
                        Text("Developer: Marvin Codillo", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "marvincodillo207@gmail.com",
                            style = MaterialTheme.typography.labelSmall,
                            color = MrvnPurpleBright
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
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
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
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
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
