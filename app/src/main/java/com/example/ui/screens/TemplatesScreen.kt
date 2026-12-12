package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Starter Template", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Generates a real, buildable Android Gradle Kotlin WebView project ready for GitHub Actions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(templates, key = { it.id }) { tpl ->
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
                            Text(tpl.name, style = MaterialTheme.typography.titleMedium)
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
                    Spacer(Modifier.height(10.dp))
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
                        text = "Use Starter Template",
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
