package com.example.system

import com.example.model.AutoPowerOnStatus
import com.example.model.HardwareProbeSnapshot
import com.example.model.PowerLogEntry

data class ControllerExecutionResult(
    val newStatus: AutoPowerOnStatus,
    val desiredEnabled: Boolean,
    val logEntry: PowerLogEntry
)

class AutoPowerController {

    fun setAutoPowerOn(
        enable: Boolean,
        snapshot: HardwareProbeSnapshot
    ): ControllerExecutionResult {
        val targetValue = if (enable) "1" else "0"
        val now = System.currentTimeMillis()

        // If genuinely running with platform/system UID (e.g., OEM preinstalled build)
        if (snapshot.isSystemApp && (snapshot.processUid == 1000 || snapshot.hasRebootPermission)) {
            val propWrite = SystemPropertyReader.runSystemPropertyWrite(
                "persist.sys.poweron.auto_boot",
                targetValue
            )
            if (propWrite.isSuccess) {
                return ControllerExecutionResult(
                    newStatus = if (enable) AutoPowerOnStatus.ACTIVE_SYSTEM_VERIFIED else AutoPowerOnStatus.DISABLED,
                    desiredEnabled = enable,
                    logEntry = PowerLogEntry(
                        timestampMs = now,
                        tag = "SYSTEM_EXEC",
                        messageAr = if (enable) {
                            "تم تفعيل خاصية Auto Power On على مستوى النظام (persist.sys.poweron.auto_boot=1)."
                        } else {
                            "تم تعطيل خاصية Auto Power On على مستوى النظام (persist.sys.poweron.auto_boot=0)."
                        },
                        messageEn = if (enable) {
                            "Auto Power On enabled via System privilege (persist.sys.poweron.auto_boot=1)."
                        } else {
                            "Auto Power On disabled via System privilege (persist.sys.poweron.auto_boot=0)."
                        }
                    )
                )
            }
        }

        // Standard Android APK mode: honest, safe OS charger & boot monitoring without Root or Firmware edits
        return if (enable) {
            ControllerExecutionResult(
                newStatus = AutoPowerOnStatus.ACTIVE_OS_MONITOR,
                desiredEnabled = true,
                logEntry = PowerLogEntry(
                    timestampMs = now,
                    tag = "OS_MONITOR_ON",
                    messageAr = "تم تفعيل وضع المراقبة النشط في Power On (الشاحن والبطارية والإقلاع). ملاحظة: أثناء إغلاق الجهاز بالكامل يظل الإقلاع التلقائي خاضعًا لـ Bootloader المصنع (${snapshot.manufacturer} ${snapshot.model}).",
                    messageEn = "Power On OS monitor enabled (charger telemetry & BOOT_COMPLETED tracking). Note: while fully powered off, auto-boot depends on OEM Bootloader policy (${snapshot.manufacturer} ${snapshot.model})."
                )
            )
        } else {
            ControllerExecutionResult(
                newStatus = AutoPowerOnStatus.DISABLED,
                desiredEnabled = false,
                logEntry = PowerLogEntry(
                    timestampMs = now,
                    tag = "OS_MONITOR_OFF",
                    messageAr = "تم تعطيل وضع Power On وحفظ الحالة بنجاح.",
                    messageEn = "Power On monitoring disabled and state saved."
                )
            )
        }
    }
}
