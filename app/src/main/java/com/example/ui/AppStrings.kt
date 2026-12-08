package com.example.ui

import com.example.model.AppLanguage
import com.example.model.AutoPowerOnStatus
import com.example.model.CheckStatus
import com.example.model.OemBootProfile

object AppStrings {

    fun isArabic(lang: AppLanguage): Boolean = lang == AppLanguage.ARABIC

    fun statusTitle(status: AutoPowerOnStatus, lang: AppLanguage): String = when (status) {
        AutoPowerOnStatus.DISABLED -> if (isArabic(lang)) "معطّل (Disabled)" else "Disabled"
        AutoPowerOnStatus.ACTIVE_OS_MONITOR -> if (isArabic(lang)) {
            "مراقبة نشطة (Android OS Monitor)"
        } else {
            "Active (Android OS Charger & Boot Monitor)"
        }
        AutoPowerOnStatus.ACTIVE_SYSTEM_VERIFIED -> if (isArabic(lang)) {
            "مفعّل على مستوى النظام (System App)"
        } else {
            "Active (System App Verified)"
        }
    }

    fun statusBadge(status: CheckStatus, lang: AppLanguage): String = when (status) {
        CheckStatus.SUPPORTED -> if (isArabic(lang)) "مدعوم" else "Supported"
        CheckStatus.HARDWARE_LIMITED -> if (isArabic(lang)) "مقيد بالعتاد" else "OEM Hardware Limit"
        CheckStatus.INFO -> if (isArabic(lang)) "قياسي" else "Standard"
    }

    fun profileLabel(profile: OemBootProfile, lang: AppLanguage): String = when (profile) {
        OemBootProfile.AUTO_DETECT -> if (isArabic(lang)) "اكتشاف تلقائي (موصى به)" else "Auto-Detect (Recommended)"
        OemBootProfile.SAMSUNG_UNISOC_LPM -> "Samsung Galaxy A03 (Unisoc T606)"
        OemBootProfile.SAMSUNG_LPM -> "Samsung Exynos (SBoot / LPM)"
        OemBootProfile.QUALCOMM_ABL -> "Qualcomm (ABL)"
        OemBootProfile.MEDIATEK_KPOC -> "MediaTek (Charger)"
    }
}
