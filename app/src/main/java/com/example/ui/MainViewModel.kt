package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LanguagePreferences
import com.example.data.LiveNetworkStatus
import com.example.data.NetworkModeController
import com.example.data.NetworkModeSpec
import com.example.data.SwitchOutcome
import com.example.data.SystemInfoCollector
import com.example.data.SystemSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
  NETWORK,
  SYSTEM,
  ABOUT,
}

sealed interface SystemInfoUiState {
  data object Loading : SystemInfoUiState
  data class Ready(val snapshot: SystemSnapshot) : SystemInfoUiState
}

data class MainUiState(
  val currentDestination: AppDestination = AppDestination.NETWORK,
  val liveNetwork: LiveNetworkStatus = LiveNetworkStatus(),
  val systemInfoState: SystemInfoUiState = SystemInfoUiState.Loading,
  val isExecutingMode: Boolean = false,
  val lastOutcome: SwitchOutcome? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  val networkController = NetworkModeController(application)
  val systemCollector = SystemInfoCollector(application, networkController)
  private val languagePrefs = LanguagePreferences(application)

  val languageCode: StateFlow<String> = languagePrefs.languageFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = LanguagePreferences.LANG_AR,
  )

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private var rootCheckDone = false
  private var rootAvailable = false

  init {
    refreshAll()
  }

  fun selectDestination(destination: AppDestination) {
    _uiState.update { it.copy(currentDestination = destination) }
    if (destination == AppDestination.SYSTEM) {
      refreshSystemInfo()
    } else if (destination == AppDestination.NETWORK) {
      refreshNetworkStatus()
    }
  }

  fun toggleLanguage() {
    val next = if (languageCode.value == LanguagePreferences.LANG_AR) {
      LanguagePreferences.LANG_EN
    } else {
      LanguagePreferences.LANG_AR
    }
    viewModelScope.launch {
      languagePrefs.setLanguage(next)
    }
  }

  fun refreshAll() {
    viewModelScope.launch {
      if (!rootCheckDone) {
        rootAvailable = networkController.hasRootAccess()
        rootCheckDone = true
      }
      val live = networkController.readLiveStatus(
        rootChecked = rootCheckDone,
        rootAvailable = rootAvailable,
      )
      _uiState.update { it.copy(liveNetwork = live) }
      refreshSystemInfo()
    }
  }

  fun refreshNetworkStatus() {
    val live = networkController.readLiveStatus(
      rootChecked = rootCheckDone,
      rootAvailable = rootAvailable,
    )
    _uiState.update { it.copy(liveNetwork = live) }
  }

  fun refreshSystemInfo() {
    viewModelScope.launch {
      val snapshot = systemCollector.collect()
      _uiState.update { it.copy(systemInfoState = SystemInfoUiState.Ready(snapshot)) }
    }
  }

  fun onModeSelected(mode: NetworkModeSpec) {
    if (_uiState.value.isExecutingMode) return
    viewModelScope.launch {
      _uiState.update { it.copy(isExecutingMode = true) }
      if (!rootCheckDone) {
        rootAvailable = networkController.hasRootAccess()
        rootCheckDone = true
      }
      val outcome = networkController.applyNetworkMode(mode, rootAvailable)
      val updatedStatus = networkController.readLiveStatus(
        rootChecked = rootCheckDone,
        rootAvailable = rootAvailable,
      )
      _uiState.update {
        it.copy(
          isExecutingMode = false,
          lastOutcome = outcome,
          liveNetwork = updatedStatus,
        )
      }
    }
  }

  fun openTestingMenu() {
    val outcome = networkController.openHiddenRadioMenuOrFallback()
    _uiState.update { it.copy(lastOutcome = outcome) }
  }

  fun openOfficialSettings() {
    val outcome = networkController.openOfficialNetworkSettings()
    _uiState.update { it.copy(lastOutcome = outcome) }
  }

  fun openSecretCodeDialer() {
    val outcome = networkController.openSecretCodeDialer()
    _uiState.update { it.copy(lastOutcome = outcome) }
  }

  fun onPermissionResultChanged() {
    refreshNetworkStatus()
    refreshSystemInfo()
  }

  fun buildClipboardSummary(): String {
    val snap = (_uiState.value.systemInfoState as? SystemInfoUiState.Ready)?.snapshot ?: return ""
    return buildString {
      appendLine("Network Mode – System Snapshot")
      appendLine("==============================")
      appendLine("Device: ${snap.manufacturer} ${snap.model} (${snap.device})")
      appendLine("Hardware: ${snap.hardware}")
      appendLine("Android: ${snap.androidVersion} (API ${snap.apiLevel})")
      if (snap.securityPatch.isNotBlank()) appendLine("Security Patch: ${snap.securityPatch}")
      appendLine("Build: ${snap.buildNumber}")
      appendLine("UI/Fingerprint: ${snap.uiVersion}")
      appendLine("CPU: ${snap.socName} | ${snap.cpuCores} cores | ${snap.abis}")
      if (snap.cpuFreqRange.isNotBlank()) appendLine("CPU Freq: ${snap.cpuFreqRange}")
      appendLine("RAM: ${systemCollector.formatBytes(snap.availRamBytes)} free / ${systemCollector.formatBytes(snap.totalRamBytes)} total")
      appendLine("Storage: ${systemCollector.formatBytes(snap.availStorageBytes)} free / ${systemCollector.formatBytes(snap.totalStorageBytes)} total")
      appendLine("Display: ${snap.resolutionPx} | ${snap.densityDpi} | ${snap.refreshRateHz}")
      appendLine("Battery: ${snap.batteryPercent}% (${snap.batteryStatus}) | ${snap.batteryTempC} | ${snap.batteryVoltageMv} | ${snap.batteryHealth}")
      appendLine("Network: ${snap.connectionType} | Cellular: ${snap.cellularGeneration}")
      if (snap.kernelVersion.isNotBlank()) appendLine("Kernel: ${snap.kernelVersion}")
      if (snap.buildDate.isNotBlank()) appendLine("Build Date: ${snap.buildDate}")
    }
  }
}
