package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TemplateItem
import com.example.data.templates.TemplatesRepository
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnPurple

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TemplatesScreen(
    onUseTemplate: (TemplateItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val templates = TemplatesRepository.allTemplates
    val categories = remember { listOf("All") + templates.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(selectedCategory, search) {
        templates.filter { tpl ->
            val catOk = selectedCategory == "All" || tpl.category == selectedCategory
            val qOk = search.isBlank() ||
                tpl.name.contains(search, ignoreCase = true) ||
                tpl.description.contains(search, ignoreCase = true) ||
                tpl.tags.any { it.contains(search, ignoreCase = true) }
            catOk && qOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Templates Library (${templates.size})", style = MaterialTheme.typography.headlineSmall)
        Text(
            "1-Click launch any original app template with ready HTML5, CSS, JS, Manifest & Java code.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search templates (Shop, Radio, News, Chat, Game...)") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { tpl ->
                MrvnSurfaceCard(modifier = Modifier.testTag("template_card_${tpl.id}")) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProjectIconBadge(
                            appName = tpl.name,
                            iconUri = "",
                            primaryHex = tpl.accentColorHex,
                            accentHex = tpl.secondaryColorHex,
                            size = 50.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tpl.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${tpl.category} • ${tpl.appType.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MrvnCyan
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tpl.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tpl.tags.forEach { tag ->
                            Surface(
                                color = MrvnPurple.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    tag,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MrvnCyan
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    MrvnGradientButton(
                        text = "1-Click Use Template",
                        icon = Icons.Filled.Bolt,
                        onClick = { onUseTemplate(tpl) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "use_template_${tpl.id}"
                    )
                }
            }
        }
    }
}
