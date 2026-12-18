package com.example.data

import androidx.annotation.StringRes
import com.example.R

/**
 * Standard Android RIL preferred network mode codes matching user specification:
 * 2G Only = 1, 3G Only = 2, 4G/LTE Only = 11, 5G Only = 23,
 * 2G/3G/4G Auto = 9, 2G/3G/4G/5G Auto = 26.
 */
enum class NetworkModeSpec(
  val rilCode: Int,
  @StringRes val titleRes: Int,
  @StringRes val subtitleRes: Int,
  val badgeLabel: String,
  val requires5gHardware: Boolean = false,
) {
  ONLY_2G(
    rilCode = 1,
    titleRes = R.string.mode_2g_title,
    subtitleRes = R.string.mode_2g_sub,
    badgeLabel = "2G",
  ),
  ONLY_3G(
    rilCode = 2,
    titleRes = R.string.mode_3g_title,
    subtitleRes = R.string.mode_3g_sub,
    badgeLabel = "3G",
  ),
  ONLY_4G(
    rilCode = 11,
    titleRes = R.string.mode_4g_title,
    subtitleRes = R.string.mode_4g_sub,
    badgeLabel = "4G LTE",
  ),
  ONLY_5G(
    rilCode = 23,
    titleRes = R.string.mode_5g_title,
    subtitleRes = R.string.mode_5g_sub,
    badgeLabel = "5G NR",
    requires5gHardware = true,
  ),
  AUTO_2G_3G_4G(
    rilCode = 9,
    titleRes = R.string.mode_auto_4g_title,
    subtitleRes = R.string.mode_auto_4g_sub,
    badgeLabel = "AUTO 4G",
  ),
  AUTO_2G_3G_4G_5G(
    rilCode = 26,
    titleRes = R.string.mode_auto_5g_title,
    subtitleRes = R.string.mode_auto_5g_sub,
    badgeLabel = "AUTO 5G",
    requires5gHardware = true,
  );

  companion object {
    fun fromRilCode(code: Int?): NetworkModeSpec? = entries.firstOrNull { it.rilCode == code }
  }
}

sealed class SwitchOutcome {
  data class RootApplied(val mode: NetworkModeSpec) : SwitchOutcome()
  data class RootFailedFallback(val reason: String, val fallbackOutcome: SwitchOutcome) : SwitchOutcome()
  data class HiddenMenuOpened(val componentName: String) : SwitchOutcome()
  data class SettingsFallbackOpened(val action: String) : SwitchOutcome()
  data object DialerOpened : SwitchOutcome()
  data object AllBlocked : SwitchOutcome()
}

data class LiveNetworkStatus(
  val activeGeneration: String = "Unknown",
  val transportLabel: String = "Unknown",
  val isWifiConnected: Boolean = false,
  val isCellularConnected: Boolean = false,
  val carrierName: String = "",
  val dataStateLabel: String = "",
  val simStateLabel: String = "",
  val preferredRilCode: Int? = null,
  val is5gSupported: Boolean? = null,
  val hasPhonePermission: Boolean = false,
  val isRootAvailable: Boolean = false,
  val rootCheckCompleted: Boolean = false,
  val activeSubIdCount: Int = 0,
)
