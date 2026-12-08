package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ArchitectureNote
import com.example.ui.AppStrings
import com.example.ui.PowerOnUiState

@Composable
fun IntegrationScreen(
    uiState: PowerOnUiState,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.preferences.language
    val isAr = AppStrings.isArabic(lang)
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isAr) {
                            "البنية التقنية للطاقة في Android"
                        } else {
                            "Android Power & Boot Architecture"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (isAr) {
                            "توضيح الطبقات المسؤولة عن الشحن والإقلاع في جهازك، مع إمكانية مشاركة تقرير الفحص الكامل للجهاز دون الحاجة لأي تعديل على النظام."
                        } else {
                            "Overview of the hardware and OS layers handling charging and boot on your device, plus one-tap diagnostics report export."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val reportText = buildFullShareReport(uiState)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Power On - Device Compatibility Report")
                                putExtra(Intent.EXTRA_TEXT, reportText)
                            }
                            runCatching {
                                context.startActivity(
                                    Intent.createChooser(
                                        shareIntent,
                                        if (isAr) "مشاركة تقرير الجهاز" else "Share Device Report"
                                    )
                                )
                            }.onFailure {
                                onShowMessage(
                                    if (isAr) "لا يوجد تطبيق مشاركة متاح" else "No share app available"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("share_integration_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(id = R.string.cd_share_report),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "تصدير / مشاركة تقرير الفحص" else "Export / Share Device Report"
                        )
                    }
                }
            }
        }

        items(uiState.architectureNotes, key = { it.id }) { note ->
            ArchitectureNoteCard(note = note, isAr = isAr)
        }
    }
}

@Composable
private fun ArchitectureNoteCard(
    note: ArchitectureNote,
    isAr: Boolean
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = note.layerTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = if (isAr) note.titleAr else note.titleEn,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = if (isAr) note.summaryAr else note.summaryEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = if (isAr) note.statusNoteAr else note.statusNoteEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun buildFullShareReport(uiState: PowerOnUiState): String {
    val sb = StringBuilder()
    val snap = uiState.report?.snapshot
    sb.appendLine("=== Power On - Device Compatibility Report ===")
    if (snap != null) {
        sb.appendLine("Device: ${snap.manufacturer} ${snap.model} (${snap.hardware})")
        sb.appendLine("Chipset: ${snap.chipsetFamily.name}")
        sb.appendLine("Android: ${snap.androidVersion} (SDK ${snap.sdkInt})")
        sb.appendLine("Bootloader: ${snap.bootloader} (verified=${snap.verifiedBootState})")
        sb.appendLine("Battery: ${snap.batteryLevel}% | ${snap.batteryVoltageMv} mV | ${snap.chargerType}")
    }
    sb.appendLine()
    uiState.report?.items?.forEach { item ->
        sb.appendLine("- ${item.titleEn}: ${item.answerEn}")
    }
    return sb.toString()
}
