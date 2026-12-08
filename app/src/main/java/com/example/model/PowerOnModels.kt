package com.example.model

enum class AppLanguage {
    ARABIC,
    ENGLISH
}

enum class OemBootProfile {
    AUTO_DETECT,
    SAMSUNG_UNISOC_LPM,
    SAMSUNG_LPM,
    QUALCOMM_ABL,
    MEDIATEK_KPOC
}

enum class AutoPowerOnStatus {
    DISABLED,
    ACTIVE_OS_MONITOR,
    ACTIVE_SYSTEM_VERIFIED
}

enum class CheckStatus {
    SUPPORTED,
    HARDWARE_LIMITED,
    INFO
}

enum class ChipsetFamily {
    QUALCOMM,
    SAMSUNG_EXYNOS,
    UNISOC,
    MEDIATEK,
    GOOGLE_TENSOR,
    EMULATOR_GENERIC,
    UNKNOWN
}

data class CompatibilityItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val answerAr: String,
    val answerEn: String,
    val status: CheckStatus,
    val detailAr: String,
    val detailEn: String,
    val evidence: String
)

data class HardwareProbeSnapshot(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val hardware: String,
    val board: String,
    val bootloader: String,
    val androidVersion: String,
    val sdkInt: Int,
    val isSamsung: Boolean,
    val chipsetFamily: ChipsetFamily,
    val isSystemApp: Boolean,
    val isUpdatedSystemApp: Boolean,
    val sourceDir: String,
    val processUid: Int,
    val hasRebootPermission: Boolean,
    val hasDevicePowerPermission: Boolean,
    val bootloaderLockedState: String,
    val verifiedBootState: String,
    val bootModeProp: String,
    val bootReasonProp: String,
    val isPowerSaveMode: Boolean,
    val isInteractive: Boolean,
    val batteryLevel: Int,
    val batteryVoltageMv: Int,
    val batteryTempC: Float,
    val batteryCurrentMa: Int?,
    val chargerType: String,
    val isCharging: Boolean,
    val rawProps: Map<String, String>
)

data class CompatibilityReport(
    val snapshot: HardwareProbeSnapshot,
    val items: List<CompatibilityItem>,
    val overallSummaryAr: String,
    val overallSummaryEn: String,
    val overallStatus: CheckStatus,
    val timestampMs: Long
)

data class ArchitectureNote(
    val id: String,
    val layerTag: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val statusNoteAr: String,
    val statusNoteEn: String
)

data class PowerLogEntry(
    val timestampMs: Long,
    val tag: String,
    val messageAr: String,
    val messageEn: String,
    val isError: Boolean = false
)

data class PowerOnPreferences(
    val desiredEnabled: Boolean = false,
    val activeStatus: AutoPowerOnStatus = AutoPowerOnStatus.DISABLED,
    val language: AppLanguage = AppLanguage.ARABIC,
    val oemProfile: OemBootProfile = OemBootProfile.AUTO_DETECT,
    val keepScreenAwakeOnCharge: Boolean = false,
    val lastBootTimestampMs: Long = 0L,
    val lastBootReason: String = "",
    val logs: List<PowerLogEntry> = emptyList()
)
