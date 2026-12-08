package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PowerOnRepository
import com.example.model.AppLanguage
import com.example.model.ArchitectureNote
import com.example.model.CompatibilityReport
import com.example.model.OemBootProfile
import com.example.model.PowerOnPreferences
import com.example.system.AutoPowerController
import com.example.system.HardwareCompatibilityEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PowerOnUiState(
    val preferences: PowerOnPreferences = PowerOnPreferences(),
    val report: CompatibilityReport? = null,
    val architectureNotes: List<ArchitectureNote> = emptyList(),
    val isScanning: Boolean = false,
    val isExecutingAction: Boolean = false
)

class PowerOnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PowerOnRepository(application.applicationContext)
    private val engine = HardwareCompatibilityEngine(application.applicationContext)
    private val controller = AutoPowerController()

    private val _uiState = MutableStateFlow(PowerOnUiState())
    val uiState: StateFlow<PowerOnUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                val currentReport = _uiState.value.report
                val updatedReport = if (currentReport != null) {
                    engine.evaluateCompatibility(currentReport.snapshot, prefs.oemProfile)
                } else {
                    null
                }
                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        report = updatedReport ?: state.report
                    )
                }
            }
        }
        runCompatibilityScan()
    }

    fun runCompatibilityScan() {
        if (_uiState.value.isScanning) return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val prefs = _uiState.value.preferences
            val (report, notes) = withContext(Dispatchers.IO) {
                val snapshot = engine.collectSnapshot()
                val evaluated = engine.evaluateCompatibility(snapshot, prefs.oemProfile)
                val architecture = engine.buildArchitectureNotes(snapshot)
                evaluated to architecture
            }
            _uiState.update {
                it.copy(
                    report = report,
                    architectureNotes = notes,
                    isScanning = false
                )
            }
        }
    }

    fun refreshBatteryTelemetryOnly() {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences
            val report = withContext(Dispatchers.IO) {
                val snapshot = engine.collectSnapshot()
                engine.evaluateCompatibility(snapshot, prefs.oemProfile)
            }
            _uiState.update { it.copy(report = report) }
        }
    }

    fun enableAutoPowerOn() {
        executePowerToggle(enable = true)
    }

    fun disableAutoPowerOn() {
        executePowerToggle(enable = false)
    }

    private fun executePowerToggle(enable: Boolean) {
        if (_uiState.value.isExecutingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExecutingAction = true) }
            val prefs = _uiState.value.preferences
            val (result, updatedReport) = withContext(Dispatchers.IO) {
                val snapshot = engine.collectSnapshot()
                val execResult = controller.setAutoPowerOn(
                    enable = enable,
                    snapshot = snapshot
                )
                val newReport = engine.evaluateCompatibility(snapshot, prefs.oemProfile)
                execResult to newReport
            }
            repository.savePowerState(
                desiredEnabled = result.desiredEnabled,
                status = result.newStatus,
                logEntry = result.logEntry
            )
            _uiState.update {
                it.copy(
                    report = updatedReport,
                    isExecutingAction = false
                )
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun setOemProfile(profile: OemBootProfile) {
        viewModelScope.launch {
            repository.setOemProfile(profile)
        }
    }

    fun setKeepScreenAwakeOnCharge(enabled: Boolean) {
        viewModelScope.launch {
            repository.setKeepScreenAwakeOnCharge(enabled)
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }
}
