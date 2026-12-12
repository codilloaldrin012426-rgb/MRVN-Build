package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CodeLanguage
import com.example.data.model.ProjectCodeFile
import com.example.engine.SyntaxHighlighter
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple

@Composable
fun CodeEditorPanel(
    files: List<ProjectCodeFile>,
    selectedFile: ProjectCodeFile?,
    content: String,
    canUndo: Boolean,
    canRedo: Boolean,
    isDirty: Boolean,
    autoSaveEnabled: Boolean,
    onSelectFile: (ProjectCodeFile) -> Unit,
    onTextChanged: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit,
    onResetToGenerated: () -> Unit,
    onFindReplaceAll: (String, String) -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFindReplace by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val language = selectedFile?.language ?: CodeLanguage.KOTLIN
    val isDark = true // Code pane always uses crisp dark IDE surface for syntax legibility
    val visualTransformation = remember(language, isDark) {
        VisualTransformation { text ->
            TransformedText(
                SyntaxHighlighter.highlight(text.text, language, isDark),
                OffsetMapping.Identity
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // File tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            files.forEach { file ->
                val isSelected = selectedFile?.relativePath == file.relativePath
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectFile(file) },
                    label = { Text(file.displayName, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MrvnPurple.copy(alpha = 0.28f),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Editor Action Toolbar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = MrvnPurple.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        language.label,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MrvnCyan
                    )
                }

                IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.testTag("editor_undo")) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                }
                IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.testTag("editor_redo")) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                }
                IconButton(
                    onClick = { showFindReplace = !showFindReplace },
                    modifier = Modifier.testTag("editor_find_replace")
                ) {
                    Icon(
                        Icons.Filled.FindReplace,
                        contentDescription = "Find & Replace",
                        tint = if (showFindReplace) MrvnCyan else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(content))
                        onCopied()
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Code")
                }
                if (selectedFile?.isAsset == false) {
                    IconButton(onClick = onResetToGenerated) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Sync with Project Config")
                    }
                }
                IconButton(onClick = onSave, modifier = Modifier.testTag("editor_save")) {
                    Icon(
                        Icons.Filled.Save,
                        contentDescription = "Save File",
                        tint = if (isDirty) Color(0xFFF59E0B) else MrvnEmerald
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = when {
                        isDirty && autoSaveEnabled -> "Auto-saving..."
                        isDirty -> "Modified"
                        else -> "Saved"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDirty) Color(0xFFF59E0B) else MrvnEmerald
                )
            }
        }

        // Find & Replace Bar
        AnimatedVisibility(visible = showFindReplace) {
            MrvnSurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = { findQuery = it },
                            label = { Text("Find") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = replaceQuery,
                            onValueChange = { replaceQuery = it },
                            label = { Text("Replace") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val matches = remember(findQuery, content) {
                            if (findQuery.isEmpty()) 0 else Regex(Regex.escape(findQuery)).findAll(content).count()
                        }
                        Text("$matches match(es)", style = MaterialTheme.typography.labelSmall, color = MrvnCyan)
                        Button(
                            onClick = { onFindReplaceAll(findQuery, replaceQuery) },
                            enabled = findQuery.isNotEmpty()
                        ) {
                            Text("Replace All")
                        }
                    }
                }
            }
        }

        // Syntax-Highlighted Monospace Editor with Line Numbers
        val lineCount = remember(content) { content.count { it == '\n' } + 1 }
        val verticalScroll = rememberScrollState()
        val horizontalScroll = rememberScrollState()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0816))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(verticalScroll)
            ) {
                // Line numbers gutter
                Column(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .background(Color(0xFF110D22), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    for (line in 1..lineCount) {
                        Text(
                            text = line.toString(),
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFF6B6396)
                            )
                        )
                    }
                }

                // Editable syntax-highlighted text
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(horizontalScroll)
                        .padding(vertical = 4.dp)
                ) {
                    BasicTextField(
                        value = content,
                        onValueChange = onTextChanged,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                            color = Color(0xFFEDE9FE)
                        ),
                        cursorBrush = SolidColor(MrvnCyan),
                        visualTransformation = visualTransformation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("code_editor_textfield")
                    )
                }
            }
        }
    }
}
