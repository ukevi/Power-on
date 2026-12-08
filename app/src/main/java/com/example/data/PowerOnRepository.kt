package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AutoPowerOnStatus
import com.example.model.OemBootProfile
import com.example.model.PowerLogEntry
import com.example.model.PowerOnPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.powerOnDataStore: DataStore<Preferences> by preferencesDataStore(name = "power_on_prefs")

class PowerOnRepository(private val context: Context) {

    private object Keys {
        val DESIRED_ENABLED = booleanPreferencesKey("desired_enabled")
        val ACTIVE_STATUS = stringPreferencesKey("active_status")
        val LANGUAGE = stringPreferencesKey("language")
        val OEM_PROFILE = stringPreferencesKey("oem_profile")
        val KEEP_SCREEN_AWAKE_ON_CHARGE = booleanPreferencesKey("keep_screen_awake_on_charge")
        val LAST_BOOT_TIMESTAMP = longPreferencesKey("last_boot_timestamp")
        val LAST_BOOT_REASON = stringPreferencesKey("last_boot_reason")
        val LOGS_SERIALIZED = stringPreferencesKey("logs_serialized")
    }

    val preferencesFlow: Flow<PowerOnPreferences> = context.powerOnDataStore.data.map { prefs ->
        PowerOnPreferences(
            desiredEnabled = prefs[Keys.DESIRED_ENABLED] ?: false,
            activeStatus = prefs[Keys.ACTIVE_STATUS]
                ?.let { runCatching { AutoPowerOnStatus.valueOf(it) }.getOrNull() }
                ?: AutoPowerOnStatus.DISABLED,
            language = prefs[Keys.LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ARABIC,
            oemProfile = prefs[Keys.OEM_PROFILE]
                ?.let { runCatching { OemBootProfile.valueOf(it) }.getOrNull() }
                ?: OemBootProfile.AUTO_DETECT,
            keepScreenAwakeOnCharge = prefs[Keys.KEEP_SCREEN_AWAKE_ON_CHARGE] ?: false,
            lastBootTimestampMs = prefs[Keys.LAST_BOOT_TIMESTAMP] ?: 0L,
            lastBootReason = prefs[Keys.LAST_BOOT_REASON] ?: "",
            logs = deserializeLogs(prefs[Keys.LOGS_SERIALIZED].orEmpty())
        )
    }

    suspend fun savePowerState(
        desiredEnabled: Boolean,
        status: AutoPowerOnStatus,
        logEntry: PowerLogEntry
    ) {
        context.powerOnDataStore.edit { prefs ->
            prefs[Keys.DESIRED_ENABLED] = desiredEnabled
            prefs[Keys.ACTIVE_STATUS] = status.name
            val existing = deserializeLogs(prefs[Keys.LOGS_SERIALIZED].orEmpty())
            prefs[Keys.LOGS_SERIALIZED] = serializeLogs((listOf(logEntry) + existing).take(30))
        }
    }

    suspend fun clearLogs() {
        context.powerOnDataStore.edit { prefs ->
            prefs[Keys.LOGS_SERIALIZED] = ""
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.powerOnDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.name
        }
    }

    suspend fun setOemProfile(profile: OemBootProfile) {
        context.powerOnDataStore.edit { prefs ->
            prefs[Keys.OEM_PROFILE] = profile.name
        }
    }

    suspend fun setKeepScreenAwakeOnCharge(enabled: Boolean) {
        context.powerOnDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_AWAKE_ON_CHARGE] = enabled
        }
    }

    suspend fun recordBootCompleted(timestampMs: Long, bootReason: String) {
        context.powerOnDataStore.edit { prefs ->
            prefs[Keys.LAST_BOOT_TIMESTAMP] = timestampMs
            prefs[Keys.LAST_BOOT_REASON] = bootReason
            val entry = PowerLogEntry(
                timestampMs = timestampMs,
                tag = "BOOT_COMPLETED",
                messageAr = "اكتمل إقلاع نظام Android بنجاح (سبب الإقلاع: ${bootReason.ifBlank { "غير محدد" }}).",
                messageEn = "Android OS boot completed normally (reason: ${bootReason.ifBlank { "unknown" }})."
            )
            val existing = deserializeLogs(prefs[Keys.LOGS_SERIALIZED].orEmpty())
            prefs[Keys.LOGS_SERIALIZED] = serializeLogs((listOf(entry) + existing).take(30))
        }
    }

    private fun serializeLogs(entries: List<PowerLogEntry>): String {
        return entries.joinToString(separator = "\n") { entry ->
            val safeTag = entry.tag.replace("|", "/")
            val safeAr = entry.messageAr.replace("|", "/").replace("\n", " ")
            val safeEn = entry.messageEn.replace("|", "/").replace("\n", " ")
            "${entry.timestampMs}|$safeTag|${entry.isError}|$safeAr|$safeEn"
        }
    }

    private fun deserializeLogs(raw: String): List<PowerLogEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            val ts = parts[0].toLongOrNull() ?: return@mapNotNull null
            PowerLogEntry(
                timestampMs = ts,
                tag = parts[1],
                isError = parts[2].toBooleanStrictOrNull() ?: false,
                messageAr = parts[3],
                messageEn = parts[4]
            )
        }
    }
}
