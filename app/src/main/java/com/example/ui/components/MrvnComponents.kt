package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.MrvnBlue
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnGradients
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnPurpleBright
import com.example.viewmodel.AppDestination

fun parseHexColor(hex: String, fallback: Color = MrvnPurple): Color {
    return runCatching {
        val clean = hex.trim().removePrefix("#")
        val parsed = when (clean.length) {
            6 -> ("FF$clean").toLong(16)
            8 -> clean.toLong(16)
            else -> return fallback
        }
        Color(parsed)
    }.getOrDefault(fallback)
}

@Composable
fun MrvnGradientButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (enabled) MrvnGradients.BrandGradient else Brush.linearGradient(
                        listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.3f))
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MrvnSurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else modifier

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun ProjectIconBadge(
    appName: String,
    iconUri: String,
    primaryHex: String,
    accentHex: String,
    size: Dp = 48.dp
) {
    val c1 = parseHexColor(primaryHex, MrvnPurple)
    val c2 = parseHexColor(accentHex, MrvnBlue)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(c1, c2))),
        contentAlignment = Alignment.Center
    ) {
        if (iconUri.isNotBlank()) {
            AsyncImage(
                model = iconUri,
                contentDescription = "$appName icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = appName.trim().take(2).uppercase().ifBlank { "AP" },
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ColorSwatchPicker(
    label: String,
    selectedHex: String,
    onHexSelected: (String) -> Unit
) {
    val presets = listOf(
        "#8B5CF6", "#3B82F6", "#22D3EE", "#10B981",
        "#F59E0B", "#EF4444", "#EC4899", "#120B2E", "#090714", "#FFFFFF"
    )
    var hexInput by remember(selectedHex) { mutableStateOf(selectedHex) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(selectedHex))
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    selectedHex.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            presets.forEach { hex ->
                val isSelected = selectedHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MrvnCyan else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable {
                            hexInput = hex
                            onHexSelected(hex)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "Selected $hex",
                            tint = if (hex == "#FFFFFF") Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = hexInput,
            onValueChange = { raw ->
                hexInput = raw
                if (raw.matches(Regex("^#[0-9A-Fa-f]{6}$"))) {
                    onHexSelected(raw.uppercase())
                }
            },
            label = { Text("Custom Hex (e.g. #8B5CF6)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun MrvnSidebarContent(
    currentDestination: AppDestination,
    projectCount: Int,
    buildCount: Int,
    onSelectDestination: (AppDestination) -> Unit,
    onOpenAboutDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        // Brand Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MrvnGradients.CardGlowGradient)
                .border(1.dp, MrvnPurple.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.img_dev_avatar),
                    contentDescription = "MRVN AI Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "MRVN APK BUILDER",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "PRO STUDIO v2.4",
                        style = MaterialTheme.typography.labelSmall,
                        color = MrvnCyan
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val items = listOf(
            Triple(AppDestination.DASHBOARD, Icons.Filled.Dashboard, null),
            Triple(AppDestination.MY_PROJECTS, Icons.Filled.FolderCopy, "$projectCount"),
            Triple(AppDestination.CREATE_PROJECT, Icons.Filled.AddCircle, null),
            Triple(AppDestination.TEMPLATES, Icons.Filled.Apps, "22"),
            Triple(AppDestination.BUILD_HISTORY, Icons.Filled.History, "$buildCount"),
            Triple(AppDestination.SETTINGS, Icons.Filled.Settings, null)
        )

        items.forEach { (dest, icon, badge) ->
            val selected = currentDestination == dest ||
                (dest == AppDestination.MY_PROJECTS && currentDestination == AppDestination.WORKSPACE)
            NavigationDrawerItem(
                label = { Text(dest.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(icon, contentDescription = null) },
                badge = badge?.let {
                    {
                        Surface(
                            color = MrvnPurple.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = it,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MrvnPurpleBright
                            )
                        }
                    }
                },
                selected = selected,
                onClick = { onSelectDestination(dest) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MrvnPurple.copy(alpha = 0.2f),
                    selectedIconColor = MrvnCyan,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("nav_${dest.name.lowercase()}")
            )
        }

        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Spacer(Modifier.height(10.dp))

        // Required Bottom Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenAboutDialog() }
                    .padding(vertical = 4.dp)
                    .testTag("about_mrvn_button")
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("About MRVN AI", style = MaterialTheme.typography.labelLarge)
            }
            Text(
                "Developer: Marvin Codillo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        runCatching {
                            val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:marvincodillo207@gmail.com"))
                            context.startActivity(mail)
                        }
                    }
                    .padding(vertical = 2.dp)
            ) {
                Icon(Icons.Filled.Email, contentDescription = null, tint = MrvnPurpleBright, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "marvincodillo207@gmail.com",
                    style = MaterialTheme.typography.labelSmall,
                    color = MrvnCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AboutMrvnDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Filled.Android, contentDescription = null, tint = MrvnPurpleBright, modifier = Modifier.size(36.dp))
        },
        title = { Text("About MRVN AI Studio") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "MRVN APK Builder Pro is an all-in-one Android APK creator, WebView converter, HTML/ZIP packager, code editor, and keystore signing studio.",
                    style = MaterialTheme.typography.bodyMedium
                )
                HorizontalDivider()
                Text("Developer: Marvin Codillo", style = MaterialTheme.typography.titleSmall)
                Text("Email: marvincodillo207@gmail.com", style = MaterialTheme.typography.labelSmall, color = MrvnCyan)
                Text(
                    "Build Engine: MRVN Packager v2.4 • RSA-2048 Signer • 22 Original Templates",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
