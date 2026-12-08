package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerOff
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AutoPowerOnStatus
import com.example.model.CheckStatus
import com.example.ui.AppStrings
import com.example.ui.PowerOnUiState
import com.example.ui.components.PowerOnElectricEmblem

@Composable
fun ControlScreen(
    uiState: PowerOnUiState,
    onEnableClick: () -> Unit,
    onDisableClick: () -> Unit,
    onOpenCompatibility: () -> Unit,
    onOpenArchitecture: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.preferences.language
    val isAr = AppStrings.isArabic(lang)
    val snapshot = uiState.report?.snapshot
    val activeStatus = uiState.preferences.activeStatus
    val isActive = activeStatus != AutoPowerOnStatus.DISABLED

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card with Power On Electrical Logo
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_power_hero_1796753204301),
                        contentDescription = stringResource(id = R.string.cd_power_hero),
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.32f),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PowerOnElectricEmblem(
                            isActive = isActive,
                            isCharging = snapshot?.isCharging == true,
                            contentDescriptionText = stringResource(id = R.string.cd_power_on_logo),
                            size = 74.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Power On",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = if (snapshot?.isSystemApp == true) "SYS" else "APK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAr) {
                                    "مراقب الطاقة والشاحن وفحص توافق الإقلاع التلقائي"
                                } else {
                                    "Charger Power Monitor & Hardware Boot Compatibility"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (snapshot != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${snapshot.manufacturer} ${snapshot.model} • ${snapshot.chipsetFamily.name} • Android ${snapshot.androidVersion}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Auto Power On Status & Live Charger Telemetry Card
        item {
            val statusColor = when (activeStatus) {
                AutoPowerOnStatus.ACTIVE_SYSTEM_VERIFIED -> MaterialTheme.colorScheme.tertiary
                AutoPowerOnStatus.ACTIVE_OS_MONITOR -> MaterialTheme.colorScheme.primary
                AutoPowerOnStatus.DISABLED -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val containerTint = when (activeStatus) {
                AutoPowerOnStatus.ACTIVE_SYSTEM_VERIFIED -> MaterialTheme.colorScheme.tertiaryContainer
                AutoPowerOnStatus.ACTIVE_OS_MONITOR -> MaterialTheme.colorScheme.primaryContainer
                AutoPowerOnStatus.DISABLED -> MaterialTheme.colorScheme.surfaceVariant
            }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "حالة التشغيل التلقائي" else "Auto Power On Status",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = containerTint,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = AppStrings.statusTitle(activeStatus, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryChip(
                            icon = Icons.Filled.BatteryChargingFull,
                            label = if (isAr) "الشاحن" else "Charger",
                            value = snapshot?.let { "${it.chargerType} (${it.batteryLevel}%)" } ?: "--",
                            highlight = snapshot?.isCharging == true,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryChip(
                            icon = Icons.Filled.Bolt,
                            label = if (isAr) "الجهد" else "Voltage",
                            value = snapshot?.takeIf { it.batteryVoltageMv > 0 }
                                ?.let { "${it.batteryVoltageMv} mV" } ?: "--",
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryChip(
                            icon = Icons.Filled.Shield,
                            label = "SoC",
                            value = snapshot?.chipsetFamily?.name ?: "--",
                            highlight = snapshot?.isSystemApp == true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Primary Control Buttons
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isAr) "التحكم في التشغيل والمراقبة" else "Power On Controls",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isAr) {
                            "يفعّل مراقبة الشاحن وإبقاء الشاشة نشطة وتسجيل اكتمال الإقلاع (BOOT_COMPLETED) بأمان كتطبيق Android قياسي بدون Root أو تعديل النظام."
                        } else {
                            "Activates charger telemetry, wake-on-charge (when open), and BOOT_COMPLETED tracking safely as a standard Android APK without Root."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onEnableClick,
                        enabled = !uiState.isExecutingAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("enable_auto_power_on_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PowerSettingsNew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Enable Auto Power On",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onDisableClick,
                        enabled = !uiState.isExecutingAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("disable_auto_power_on_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PowerOff,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Disable Auto Power On",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Device Compatibility Quick Summary Card
        item {
            val report = uiState.report
            Card(
                onClick = onOpenCompatibility,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.testTag("compatibility_summary_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAr) "حالة توافق الجهاز" else "Device Compatibility Status",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (report != null) {
                            val badgeColor = when (report.overallStatus) {
                                CheckStatus.SUPPORTED -> MaterialTheme.colorScheme.tertiary
                                CheckStatus.HARDWARE_LIMITED -> MaterialTheme.colorScheme.secondary
                                CheckStatus.INFO -> MaterialTheme.colorScheme.primary
                            }
                            Text(
                                text = AppStrings.statusBadge(report.overallStatus, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor
                            )
                        }
                    }

                    Text(
                        text = if (report == null) {
                            if (isAr) "جارٍ فحص العتاد..." else "Scanning hardware..."
                        } else if (isAr) {
                            report.overallSummaryAr
                        } else {
                            report.overallSummaryEn
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "عرض فحص التوافق الكامل" else "Inspect Full Compatibility Check",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 5-Stage Lifecycle Card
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isAr) {
                            "تسلسل الطاقة والإقلاع (من العتاد إلى Android)"
                        } else {
                            "Power & Boot Lifecycle (Hardware → Android OS)"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )

                    BootStageRow(
                        stepNumber = "1",
                        layerTag = "PMIC / HW",
                        title = if (isAr) "إغلاق الهاتف بالكامل عند نفاد البطارية" else "Battery Depleted & Full Shutdown",
                        subtitle = if (isAr) "تتوقف جميع التطبيقات؛ تتولى دائرة الطاقة مراقبة المنفذ." else "All apps stop; PMIC hardware monitors USB VBUS.",
                        isHardwareLayer = true
                    )
                    BootStageRow(
                        stepNumber = "2",
                        layerTag = "BOOTLOADER",
                        title = if (isAr) "اكتشاف الشاحن في طبقة المصنع (OEM SBoot)" else "OEM Bootloader Charger Detection",
                        subtitle = if (isAr) "يتحكم Bootloader بدخول وضع الشحن المغلق (LPM) أو الإقلاع." else "Factory Bootloader governs offline LPM vs auto-boot.",
                        isHardwareLayer = true
                    )
                    BootStageRow(
                        stepNumber = "3",
                        layerTag = "OEM LOGO",
                        title = if (isAr) "ظهور شعار Samsung أثناء بدء التشغيل" else "Samsung Boot Logo Appears",
                        subtitle = if (isAr) "يبدأ Kernel ثم نظام Android بالإقلاع." else "Kernel initializes and mounts Android.",
                        isHardwareLayer = false
                    )
                    BootStageRow(
                        stepNumber = "4",
                        layerTag = "POWER ON",
                        title = if (isAr) "اكتمال التشغيل واستقبال حدث BOOT_COMPLETED" else "Android OS Ready & BOOT_COMPLETED Logged",
                        subtitle = if (isAr) "يراقب التطبيق الشحن والفولتية وحالة البطارية مباشرة." else "Power On logs boot telemetry & live charger metrics.",
                        isHardwareLayer = false
                    )

                    OutlinedButton(
                        onClick = onOpenArchitecture,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_architecture_button"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) {
                                "عرض تفاصيل البنية ومشاركة التقرير"
                            } else {
                                "View Power Architecture & Share Report"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(14.dp),
                    tint = if (highlight) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = if (highlight) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BootStageRow(
    stepNumber: String,
    layerTag: String,
    title: String,
    subtitle: String,
    isHardwareLayer: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (isHardwareLayer) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                style = MaterialTheme.typography.labelLarge,
                color = if (isHardwareLayer) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.primary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = layerTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHardwareLayer) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
