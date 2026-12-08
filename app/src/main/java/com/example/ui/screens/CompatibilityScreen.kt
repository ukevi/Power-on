package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.CheckStatus
import com.example.model.CompatibilityItem
import com.example.ui.AppStrings
import com.example.ui.PowerOnUiState

@Composable
fun CompatibilityScreen(
    uiState: PowerOnUiState,
    onRunScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.preferences.language
    val isAr = AppStrings.isArabic(lang)
    val report = uiState.report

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
                        text = if (isAr) "اختبار التوافق وفحص العتاد" else "Device Compatibility Probe",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (isAr) {
                            "فحص حقيقي لمعمارية المعالج، حالة Bootloader الرسمية، صلاحيات التطبيق، وبيانات البطارية والشاحن."
                        } else {
                            "Live hardware inspection of SoC architecture, Verified Boot state, app privileges, and battery/charger telemetry."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRunScan,
                        enabled = !uiState.isScanning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("run_compatibility_scan_button")
                    ) {
                        if (uiState.isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "إعادة فحص التوافق الآن" else "Re-run Hardware Compatibility Scan"
                        )
                    }
                }
            }
        }

        if (report != null) {
            items(report.items, key = { it.id }) { item ->
                CompatibilityCheckCard(item = item, isAr = isAr, lang = lang)
            }

            item {
                val snap = report.snapshot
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
                        Text(
                            text = if (isAr) "بيانات الفحص الفعلي للجهاز (Raw Probe)" else "Live Hardware & System Probe",
                            style = MaterialTheme.typography.titleMedium
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProbeRow("Manufacturer / Brand", "${snap.manufacturer} / ${snap.brand}")
                        ProbeRow("Model / Device", "${snap.model} (${snap.device})")
                        ProbeRow("Hardware / Board", "${snap.hardware} / ${snap.board}")
                        ProbeRow("Chipset Family", snap.chipsetFamily.name)
                        ProbeRow("Bootloader", snap.bootloader)
                        ProbeRow("Verified Boot / Locked", "${snap.verifiedBootState} / locked=${snap.bootloaderLockedState}")
                        ProbeRow("Boot Mode / Reason", "${snap.bootModeProp} / ${snap.bootReasonProp}")
                        ProbeRow("Package Type / UID", "isSystem=${snap.isSystemApp}, uid=${snap.processUid}")
                        ProbeRow("Power Save / Screen On", "${snap.isPowerSaveMode} / ${snap.isInteractive}")
                        ProbeRow(
                            "Battery / Charger",
                            "${snap.batteryLevel}% • ${snap.batteryVoltageMv} mV • ${snap.batteryTempC}°C • ${snap.chargerType}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompatibilityCheckCard(
    item: CompatibilityItem,
    isAr: Boolean,
    lang: AppLanguage
) {
    val (tint, container, icon) = when (item.status) {
        CheckStatus.SUPPORTED -> Triple(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.tertiaryContainer,
            Icons.Filled.CheckCircle
        )
        CheckStatus.HARDWARE_LIMITED -> Triple(
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.secondaryContainer,
            Icons.Filled.WarningAmber
        )
        CheckStatus.INFO -> Triple(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer,
            Icons.Filled.Info
        )
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
        modifier = Modifier.testTag("compat_item_${item.id}")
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
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = AppStrings.statusBadge(item.status, lang),
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isAr) item.titleAr else item.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = container,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = AppStrings.statusBadge(item.status, lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = tint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = if (isAr) item.answerAr else item.answerEn,
                style = MaterialTheme.typography.labelLarge,
                color = tint
            )

            Text(
                text = if (isAr) item.detailAr else item.detailEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = item.evidence,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ProbeRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.44f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.56f)
        )
    }
}
