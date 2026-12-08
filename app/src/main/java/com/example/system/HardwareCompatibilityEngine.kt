package com.example.system

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import com.example.model.ArchitectureNote
import com.example.model.CheckStatus
import com.example.model.ChipsetFamily
import com.example.model.CompatibilityItem
import com.example.model.CompatibilityReport
import com.example.model.HardwareProbeSnapshot
import com.example.model.OemBootProfile

class HardwareCompatibilityEngine(private val context: Context) {

    fun collectSnapshot(): HardwareProbeSnapshot {
        val appInfo = context.applicationInfo
        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
        val uid = Process.myUid()

        val hasReboot = context.checkSelfPermission("android.permission.REBOOT") ==
            PackageManager.PERMISSION_GRANTED
        val hasDevicePower = context.checkSelfPermission("android.permission.DEVICE_POWER") ==
            PackageManager.PERMISSION_GRANTED

        val propKeys = listOf(
            "ro.bootmode",
            "ro.boot.mode",
            "ro.boot.hardware",
            "ro.hardware.chipname",
            "ro.board.platform",
            "ro.boot.flash.locked",
            "ro.boot.verifiedbootstate",
            "ro.boot.vbmeta.device_state",
            "ro.boot.bootreason",
            "sys.boot.reason",
            "ro.build.type",
            "persist.sys.poweron.auto_boot"
        )
        val rawProps = propKeys.associateWith { SystemPropertyReader.get(it, "") }
            .filterValues { it.isNotEmpty() }

        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        val model = Build.MODEL.orEmpty()
        val device = Build.DEVICE.orEmpty()
        val hardware = Build.HARDWARE.orEmpty()
        val board = Build.BOARD.orEmpty()
        val platform = rawProps["ro.board.platform"].orEmpty()
        val chipname = rawProps["ro.hardware.chipname"].orEmpty()
        val isSamsung = manufacturer.equals("samsung", ignoreCase = true) ||
            brand.equals("samsung", ignoreCase = true)

        val chipsetFamily = detectChipsetFamily(
            model = model,
            device = device,
            hardware = hardware,
            board = board,
            platform = platform,
            chipname = chipname
        )

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSaveMode = powerManager?.isPowerSaveMode ?: false
        val isInteractive = powerManager?.isInteractive ?: true

        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.let { intent ->
            val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (rawLevel >= 0 && scale > 0) (rawLevel * 100) / scale else -1
        } ?: -1
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val tempC = if (tempTenths >= 0) tempTenths / 10f else -1f
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = plugged != 0 ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val chargerType = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> if (isCharging) "External" else "Disconnected"
        }

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val currentMicroAmps = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val currentMa = currentMicroAmps?.takeIf { it != Int.MIN_VALUE }?.let { it / 1000 }

        return HardwareProbeSnapshot(
            manufacturer = manufacturer.ifBlank { "Unknown" },
            brand = brand.ifBlank { "Unknown" },
            model = model.ifBlank { "Unknown" },
            device = device.ifBlank { "Unknown" },
            hardware = hardware.ifBlank { "Unknown" },
            board = board.ifBlank { "Unknown" },
            bootloader = Build.BOOTLOADER.orEmpty().ifBlank { "Unknown" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
            sdkInt = Build.VERSION.SDK_INT,
            isSamsung = isSamsung,
            chipsetFamily = chipsetFamily,
            isSystemApp = isSystem,
            isUpdatedSystemApp = isUpdatedSystem,
            sourceDir = appInfo.sourceDir.orEmpty(),
            processUid = uid,
            hasRebootPermission = hasReboot,
            hasDevicePowerPermission = hasDevicePower,
            bootloaderLockedState = rawProps["ro.boot.flash.locked"]
                ?: rawProps["ro.boot.vbmeta.device_state"]
                ?: "unknown",
            verifiedBootState = rawProps["ro.boot.verifiedbootstate"] ?: "unknown",
            bootModeProp = rawProps["ro.boot.mode"] ?: rawProps["ro.bootmode"] ?: "normal",
            bootReasonProp = rawProps["ro.boot.bootreason"] ?: rawProps["sys.boot.reason"] ?: "unknown",
            isPowerSaveMode = isPowerSaveMode,
            isInteractive = isInteractive,
            batteryLevel = level,
            batteryVoltageMv = voltageMv,
            batteryTempC = tempC,
            batteryCurrentMa = currentMa,
            chargerType = chargerType,
            isCharging = isCharging,
            rawProps = rawProps
        )
    }

    fun evaluateCompatibility(
        snapshot: HardwareProbeSnapshot,
        profileOverride: OemBootProfile = OemBootProfile.AUTO_DETECT
    ): CompatibilityReport {
        val effectiveFamily = when (profileOverride) {
            OemBootProfile.AUTO_DETECT -> snapshot.chipsetFamily
            OemBootProfile.SAMSUNG_UNISOC_LPM -> ChipsetFamily.UNISOC
            OemBootProfile.SAMSUNG_LPM -> ChipsetFamily.SAMSUNG_EXYNOS
            OemBootProfile.QUALCOMM_ABL -> ChipsetFamily.QUALCOMM
            OemBootProfile.MEDIATEK_KPOC -> ChipsetFamily.MEDIATEK
        }
        val isSamsungProfile = snapshot.isSamsung ||
            profileOverride == OemBootProfile.SAMSUNG_UNISOC_LPM ||
            profileOverride == OemBootProfile.SAMSUNG_LPM

        val item1BootOnCharger = when {
            effectiveFamily == ChipsetFamily.UNISOC -> CompatibilityItem(
                id = "boot_on_charger",
                titleAr = "1. هل يدعم التشغيل عند توصيل الشاحن؟",
                titleEn = "1. Does the device support Auto Boot on Charger?",
                answerAr = "مقيّد في النظام الأصلي (Stock SBoot / Unisoc)",
                answerEn = "Restricted on Stock Firmware (SBoot / Unisoc)",
                status = CheckStatus.HARDWARE_LIMITED,
                detailAr = "على أجهزة Samsung بمعالج Unisoc (مثل Galaxy A03 / T606)، عند إغلاق الهاتف بالكامل يدخل الجهاز وضع الشحن المغلق (LPM) عبر Bootloader المصنع، ولا تسمح صلاحيات التطبيقات العادية بتجاوزه تلقائيًا بدون دعم رسمي من الشركة المصنّعة.",
                detailEn = "On stock Samsung Unisoc devices (e.g., Galaxy A03 / T606), full power-off charging enters factory LPM via OEM SBoot. Standard Android apps cannot bypass offline charging without OEM bootloader support.",
                evidence = "oem=${snapshot.manufacturer}, chipset=UNISOC, hw=${snapshot.hardware}"
            )
            effectiveFamily == ChipsetFamily.QUALCOMM && !isSamsungProfile -> CompatibilityItem(
                id = "boot_on_charger",
                titleAr = "1. هل يدعم التشغيل عند توصيل الشاحن؟",
                titleEn = "1. Does the device support Auto Boot on Charger?",
                answerAr = "مدعوم عتاديًا فقط في طبقة Bootloader",
                answerEn = "Hardware-level Bootloader feature only",
                status = CheckStatus.INFO,
                detailAr = "معمارية Qualcomm تتحكم بالإقلاع عند الشاحن في طبقة Bootloader (PMIC/ABL) قبل بدء Android، بينما يعمل التطبيق داخل بيئة Android عند تشغيل النظام.",
                detailEn = "Qualcomm platforms handle offline charger boot inside Bootloader (PMIC/ABL) before Android starts; standard apps operate once Android OS is running.",
                evidence = "chipset=${effectiveFamily.name}, hw=${snapshot.hardware}"
            )
            effectiveFamily == ChipsetFamily.EMULATOR_GENERIC -> CompatibilityItem(
                id = "boot_on_charger",
                titleAr = "1. هل يدعم التشغيل عند توصيل الشاحن؟",
                titleEn = "1. Does the device support Auto Boot on Charger?",
                answerAr = "بيئة محاكي افتراضية (بدون عتاد PMIC)",
                answerEn = "Virtual Emulator (No PMIC Hardware)",
                status = CheckStatus.INFO,
                detailAr = "المحاكي لا يمتلك دائرة شحن أو Bootloader مادي لاختبار الإقلاع من الإغلاق الكامل.",
                detailEn = "Emulator lacks physical PMIC VBUS wake hardware.",
                evidence = "hw=${snapshot.hardware}, model=${snapshot.model}"
            )
            else -> CompatibilityItem(
                id = "boot_on_charger",
                titleAr = "1. هل يدعم التشغيل عند توصيل الشاحن؟",
                titleEn = "1. Does the device support Auto Boot on Charger?",
                answerAr = "يتحكم به Bootloader الشركة المصنّعة",
                answerEn = "Controlled by OEM Bootloader",
                status = CheckStatus.HARDWARE_LIMITED,
                detailAr = "عند إغلاق الهاتف بالكامل تتوقف جميع تطبيقات Android؛ تشغيل الهاتف عند توصيل الشاحن يعتمد حصريًا على سياسة Bootloader وPMIC من الشركة المصنّعة.",
                detailEn = "When powered off, all Android apps are stopped; charger auto-boot depends strictly on the OEM Bootloader and PMIC policy.",
                evidence = "oem=${snapshot.manufacturer}, chipset=${effectiveFamily.name}"
            )
        }

        val item2Firmware = CompatibilityItem(
            id = "firmware_mod",
            titleAr = "2. هل يتطلب تعديلًا في Firmware؟",
            titleEn = "2. Does offline auto-boot depend on Firmware?",
            answerAr = "نعم على مستوى النظام الأصلي (لا يغيّره تطبيق عادي)",
            answerEn = "Yes at OEM Firmware level (untouched by standard APK)",
            status = CheckStatus.HARDWARE_LIMITED,
            detailAr = "في الهواتف غير المعدّلة (Stock ROM)، يتحكم ملف الشحن المغلق في Firmware بسلوك الشاحن أثناء الإغلاق. تطبيق Power On يعمل كتطبيق Android عادي وآمن دون المساس بالـ Firmware أو أقسام النظام.",
            detailEn = "On stock devices, the OEM offline charger daemon in Firmware controls power-off charging behavior. Power On runs safely as a standard APK without modifying Firmware or system partitions.",
            evidence = "device=${snapshot.device}, bootMode=${snapshot.bootModeProp}"
        )

        val hasSystemPriv = snapshot.isSystemApp && (snapshot.hasRebootPermission || snapshot.processUid == 1000)
        val item3SystemSig = CompatibilityItem(
            id = "system_signature",
            titleAr = "3. هل يمتلك التطبيق صلاحيات System Signature؟",
            titleEn = "3. Does the app hold System Signature privileges?",
            answerAr = if (hasSystemPriv) "نعم — يعمل بتوقيع النظام"
            else "تطبيق قياسي (User App — UID=${snapshot.processUid})",
            answerEn = if (hasSystemPriv) "Yes — Running with System Signature"
            else "Standard User App (UID=${snapshot.processUid})",
            status = if (hasSystemPriv) CheckStatus.SUPPORTED else CheckStatus.INFO,
            detailAr = if (hasSystemPriv) {
                "التطبيق مثبت كجزء من النظام مع صلاحيات المنصة الفعلية."
            } else {
                "التطبيق مثبت كتطبيق Android قياسي بدون صلاحيات نظام مقيدة، ويستخدم واجهات Android الرسمية لمراقبة الشاحن والبطارية وحالة الإقلاع بأمان تام."
            },
            detailEn = if (hasSystemPriv) {
                "App is installed on the system partition with verified platform privileges."
            } else {
                "Installed as a standard Android APK without restricted platform keys, using official Android APIs for charger telemetry and boot monitoring."
            },
            evidence = "isSystem=${snapshot.isSystemApp}, uid=${snapshot.processUid}, REBOOT=${snapshot.hasRebootPermission}"
        )

        val item4Bootloader = CompatibilityItem(
            id = "bootloader_mod",
            titleAr = "4. حالة Bootloader والوضع الأمني",
            titleEn = "4. Bootloader & Verified Boot State",
            answerAr = if (snapshot.verifiedBootState == "orange") "مفتوح (Orange)"
            else "مؤمّن (Stock / Verified Boot)",
            answerEn = if (snapshot.verifiedBootState == "orange") "Unlocked (Orange)"
            else "Locked / Stock Verified Boot",
            status = if (snapshot.verifiedBootState == "orange") CheckStatus.INFO else CheckStatus.SUPPORTED,
            detailAr = if (isSamsungProfile) {
                "الجهاز يستخدم Samsung Bootloader الرسمي (SBoot) دون أي تعديل، ويعرض التطبيق الحالة الحقيقية للعتاد والطاقة بشكل آمن ومباشر."
            } else {
                "الجهاز يعمل بإقلاع موثوق قياسي دون حاجة لأي تعديل أو أدوات خارجية لتشغيل التطبيق ومراقبة الشحن."
            },
            detailEn = if (isSamsungProfile) {
                "Running stock Samsung Bootloader (SBoot) safely; the app reads genuine hardware and power telemetry directly."
            } else {
                "Running standard Verified Boot with full support for in-OS power monitoring and battery diagnostics."
            },
            evidence = "bootloader=${snapshot.bootloader}, verifiedboot=${snapshot.verifiedBootState}, locked=${snapshot.bootloaderLockedState}"
        )

        val allItems = listOf(item1BootOnCharger, item2Firmware, item3SystemSig, item4Bootloader)
        val overallStatus = if (hasSystemPriv) CheckStatus.SUPPORTED else CheckStatus.INFO

        val summaryAr = when {
            isSamsungProfile && effectiveFamily == ChipsetFamily.UNISOC ->
                "تم التعرف على جهاز Samsung بمعالج Unisoc (${snapshot.model}). التطبيق جاهز ويعمل كتطبيق Android قياسي لمراقبة الشاحن والطاقة، مع التوضيح الصادق بأن التشغيل من الإغلاق الكامل يتحكم به Bootloader المصنع."
            isSamsungProfile ->
                "تم التعرف على جهاز Samsung (${snapshot.model} / ${effectiveFamily.name}). التطبيق يعمل بأمان كتطبيق قياسي لمراقبة الشاحن والبطارية وسجل الإقلاع."
            effectiveFamily == ChipsetFamily.EMULATOR_GENERIC ->
                "بيئة محاكي أندرويد (${snapshot.model}). فحص العتاد ومراقبة البطارية يعملان بشكل حقيقي."
            else ->
                "جهاز ${snapshot.manufacturer} ${snapshot.model} (${effectiveFamily.name}). التطبيق يعمل كتطبيق Android قياسي لمراقبة الطاقة والشحن وتسجيل الإقلاع."
        }

        val summaryEn = when {
            isSamsungProfile && effectiveFamily == ChipsetFamily.UNISOC ->
                "Samsung Unisoc device detected (${snapshot.model}). Runs cleanly as a standard Android APK for live charger & boot telemetry; power-off wake remains controlled by stock OEM Bootloader."
            isSamsungProfile ->
                "Samsung device detected (${snapshot.model} / ${effectiveFamily.name}). Runs safely as a standard APK for charger, battery, and boot monitoring."
            effectiveFamily == ChipsetFamily.EMULATOR_GENERIC ->
                "Android Emulator (${snapshot.model}). Hardware probe and battery telemetry are live."
            else ->
                "${snapshot.manufacturer} ${snapshot.model} (${effectiveFamily.name}). Ready as a standard Android APK for live charger & boot monitoring."
        }

        return CompatibilityReport(
            snapshot = snapshot,
            items = allItems,
            overallSummaryAr = summaryAr,
            overallSummaryEn = summaryEn,
            overallStatus = overallStatus,
            timestampMs = System.currentTimeMillis()
        )
    }

    fun buildArchitectureNotes(snapshot: HardwareProbeSnapshot): List<ArchitectureNote> {
        return listOf(
            ArchitectureNote(
                id = "pmic_layer",
                layerTag = "PMIC / HW",
                titleAr = "طبقة دائرة إدارة الطاقة (PMIC) واكتشاف الشاحن",
                titleEn = "Hardware PMIC & VBUS Charger Detection",
                summaryAr = "عند نفاد البطارية وإغلاق الجهاز بالكامل، تتوقف وحدة المعالجة المركزية ونظام Android تمامًا. عند توصيل الكابل، تلتقط دائرة PMIC جهد الشاحن وتوقظ الـ Bootloader.",
                summaryEn = "When battery depletes and the phone shuts down, CPU and Android OS stop completely. Plugging in the charger triggers PMIC VBUS detection to wake the Bootloader.",
                statusNoteAr = "تعمل على مستوى العتاد قبل بدء نظام التشغيل.",
                statusNoteEn = "Operates in hardware before the OS starts."
            ),
            ArchitectureNote(
                id = "bootloader_lpm",
                layerTag = "OEM BOOTLOADER",
                titleAr = "وضع الشحن المغلق في Samsung Galaxy A03 (Unisoc / SBoot)",
                titleEn = "Offline Charging Mode on Samsung Galaxy A03 (Unisoc / SBoot)",
                summaryAr = "في أجهزة Samsung مثل Galaxy A03 (معالج Unisoc T606)، يوجّه SBoot الجهاز إلى وضع LPM لعرض نسبة الشحن فقط حتى يضغط المستخدم على زر الطاقة أو يدعم الطراز الإقلاع التلقائي من المصنع.",
                summaryEn = "On Samsung devices like Galaxy A03 (Unisoc T606), stock SBoot enters LPM offline charging mode to display battery level until Power is pressed unless factory-configured otherwise.",
                statusNoteAr = "محمي بتوقيع المصنع — لا يغيّره التطبيق.",
                statusNoteEn = "Factory-signed — untouched by standard APKs."
            ),
            ArchitectureNote(
                id = "android_os_monitor",
                layerTag = "POWER ON APK",
                titleAr = "دور تطبيق Power On (مراقبة الطاقة والإقلاع)",
                titleEn = "Power On App Scope (OS Power & Boot Telemetry)",
                summaryAr = "بمجرد بدء تشغيل Android وظهور شعار Samsung واكتمال الإقلاع، يستقبل التطبيق حدث BOOT_COMPLETED، ويراقب جهد الشاحن وحرارته وتياره لحظيًا، ويبقي الشاشة نشطة أثناء الشحن عند تفعيل الخيار.",
                summaryEn = "Once Android boots past the Samsung logo, Power On logs BOOT_COMPLETED, tracks real-time charger voltage/temperature/type, and optionally keeps the screen awake while charging.",
                statusNoteAr = "يعمل فورًا عبر ملف APK قياسي بدون أي صلاحيات مقيدة.",
                statusNoteEn = "Runs cleanly as a standard APK with zero restricted privileges."
            )
        )
    }

    internal fun detectChipsetFamily(
        model: String,
        device: String,
        hardware: String,
        board: String,
        platform: String,
        chipname: String
    ): ChipsetFamily = Companion.detectChipsetFamily(model, device, hardware, board, platform, chipname)

    companion object {
        fun detectChipsetFamily(
            model: String,
            device: String,
            hardware: String,
            board: String,
            platform: String,
            chipname: String
        ): ChipsetFamily {
            val combined = "$model $device $hardware $board $platform $chipname".lowercase()
            return when {
                combined.contains("ranchu") || combined.contains("goldfish") ||
                    combined.contains("cuttlefish") || combined.contains("sdk_gphone") ->
                    ChipsetFamily.EMULATOR_GENERIC

                // Unisoc / Spreadtrum (e.g., Samsung Galaxy A03 SM-A035* = Unisoc T606 / ums9230, A03 Core SM-A032* = SC9863A)
                combined.contains("ums9230") || combined.contains("ums") ||
                    combined.contains("sc9863") || combined.contains("sp9863") ||
                    combined.contains("sprd") || combined.contains("unisoc") ||
                    combined.contains("t606") || combined.contains("t610") || combined.contains("t616") ||
                    combined.contains("sm-a035") || combined.contains("sm-a032") ||
                    Regex("""\ba03(?:core|x)?\b""").containsMatchIn(combined) ->
                    ChipsetFamily.UNISOC

                // MediaTek (e.g., Samsung Galaxy A03s SM-A037* = MT6765 Helio P35)
                combined.contains("mt6") || combined.contains("mt8") || combined.contains("mediatek") ||
                    combined.contains("dimensity") || combined.contains("helio") ||
                    combined.contains("sm-a037") || combined.contains("a03s") ->
                    ChipsetFamily.MEDIATEK

                combined.contains("qcom") || combined.contains("msm") || combined.contains("sdm") ||
                    combined.contains("kona") || combined.contains("lahaina") || combined.contains("taro") ||
                    combined.contains("kalama") || combined.contains("pineapple") || combined.contains("sm8") ||
                    combined.contains("sm7") || combined.contains("sm6") || combined.contains("sm4") ||
                    combined.contains("bengal") || combined.contains("holi") ->
                    ChipsetFamily.QUALCOMM

                combined.contains("exynos") || combined.contains("universal") ||
                    combined.contains("s5e") || combined.contains("erd") ->
                    ChipsetFamily.SAMSUNG_EXYNOS

                combined.contains("tensor") || combined.contains("gs101") || combined.contains("gs201") ||
                    combined.contains("zuma") ->
                    ChipsetFamily.GOOGLE_TENSOR

                else -> ChipsetFamily.UNKNOWN
            }
        }
    }
}
