package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Real Android network mode controller without any simulated/mock actions.
 *
 * - Root path: runs `settings put global preferred_network_mode <MODE_CODE>` via `su -c`.
 * - Non-root path: sequentially tries hidden RadioInfo/Testing components with try-catch.
 * - Fallback path: official Network Operator Settings -> Wireless Settings -> Dialer *#*#4636#*#*.
 */
class NetworkModeController(private val context: Context) {

  data class HiddenTarget(val pkg: String, val cls: String, val label: String)

  companion object {
    const val SECRET_CODE_RAW = "*#*#4636#*#*"

    /** Exact priority order requested by user for hidden RadioInfo / Testing menus. */
    val HIDDEN_RADIO_TARGETS = listOf(
      HiddenTarget(
        pkg = "com.android.phone",
        cls = "com.android.phone.settings.RadioInfo",
        label = "com.android.phone.settings.RadioInfo",
      ),
      HiddenTarget(
        pkg = "com.android.settings",
        cls = "com.android.settings.RadioInfo",
        label = "com.android.settings.RadioInfo",
      ),
      HiddenTarget(
        pkg = "com.android.settings",
        cls = "com.android.settings.TestingSettings",
        label = "com.android.settings.TestingSettings",
      ),
      HiddenTarget(
        pkg = "com.android.settings",
        cls = "com.android.settings.Settings\$RadioInfoActivity",
        label = "com.android.settings.Settings\$RadioInfoActivity",
      ),
    )

    val OFFICIAL_SETTINGS_FALLBACKS = listOf(
      Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
      Settings.ACTION_WIRELESS_SETTINGS,
    )

    private val COMMON_SU_PATHS = listOf(
      "/system/bin/su",
      "/system/xbin/su",
      "/sbin/su",
      "/system/sd/xbin/su",
      "/system/bin/failsafe/su",
      "/data/local/xbin/su",
      "/data/local/bin/su",
      "/data/local/su",
      "/su/bin/su",
    )

    fun buildRootModeCommand(rilCode: Int): String =
      "settings put global preferred_network_mode $rilCode"

    fun buildEncodedDialUri(): Uri =
      Uri.parse("tel:${Uri.encode(SECRET_CODE_RAW)}")
  }

  /** Detects whether a usable `su` binary exists on the device without freezing UI. */
  suspend fun hasRootAccess(): Boolean = withContext(Dispatchers.IO) {
    val hasSuBinary = COMMON_SU_PATHS.any { path ->
      try {
        File(path).exists()
      } catch (_: Throwable) {
        false
      }
    }
    if (!hasSuBinary) return@withContext false

    try {
      val process = ProcessBuilder("su", "-c", "id")
        .redirectErrorStream(true)
        .start()
      val finished = process.waitFor(2, TimeUnit.SECONDS)
      if (!finished) {
        process.destroyForcibly()
        return@withContext false
      }
      val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
      process.exitValue() == 0 && output.contains("uid=0")
    } catch (_: Throwable) {
      false
    }
  }

  /**
   * Applies the selected network mode:
   * - If Root (`su`) is available, executes `settings put global preferred_network_mode <CODE>`.
   * - Otherwise (or if root fails), tries the ordered hidden RadioInfo / Testing intents and
   *   then official network settings fallbacks.
   */
  suspend fun applyNetworkMode(
    mode: NetworkModeSpec,
    isRootAvailable: Boolean,
  ): SwitchOutcome {
    if (isRootAvailable) {
      val rootResult = executeRootCommand(buildRootModeCommand(mode.rilCode))
      if (rootResult.isSuccess) {
        return SwitchOutcome.RootApplied(mode)
      }
      val fallback = openHiddenRadioMenuOrFallback()
      return SwitchOutcome.RootFailedFallback(
        reason = rootResult.exceptionOrNull()?.message ?: "exit non-zero",
        fallbackOutcome = fallback,
      )
    }
    return openHiddenRadioMenuOrFallback()
  }

  private suspend fun executeRootCommand(command: String): Result<String> =
    withContext(Dispatchers.IO) {
      try {
        val process = ProcessBuilder("su", "-c", command)
          .redirectErrorStream(true)
          .start()
        val finished = process.waitFor(4, TimeUnit.SECONDS)
        if (!finished) {
          process.destroyForcibly()
          return@withContext Result.failure(IllegalStateException("timeout"))
        }
        val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
        if (process.exitValue() == 0) {
          Result.success(output)
        } else {
          Result.failure(
            IllegalStateException(output.ifBlank { "exit code ${process.exitValue()}" }),
          )
        }
      } catch (t: Throwable) {
        Result.failure(t)
      }
    }

  /**
   * Attempts to launch hidden Android RadioInfo / Testing activities in the exact required order,
   * falling back to official network operator / wireless settings if OEM blocks them.
   */
  fun openHiddenRadioMenuOrFallback(): SwitchOutcome {
    for (target in HIDDEN_RADIO_TARGETS) {
      try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
          component = ComponentName(target.pkg, target.cls)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return SwitchOutcome.HiddenMenuOpened(target.label)
      } catch (_: Throwable) {
        // Blocked or absent on this ROM/version — proceed to next candidate.
      }
    }
    return openOfficialNetworkSettings()
  }

  fun openOfficialNetworkSettings(): SwitchOutcome {
    for (action in OFFICIAL_SETTINGS_FALLBACKS) {
      try {
        val intent = Intent(action).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return SwitchOutcome.SettingsFallbackOpened(action)
      } catch (_: Throwable) {
        // Try next settings action.
      }
    }
    return SwitchOutcome.AllBlocked
  }

  /** Opens the system dialer prefilled with URL-encoded `*#*#4636#*#*` so `#` is preserved. */
  fun openSecretCodeDialer(): SwitchOutcome {
    return try {
      val intent = Intent(Intent.ACTION_DIAL, buildEncodedDialUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      SwitchOutcome.DialerOpened
    } catch (_: Throwable) {
      SwitchOutcome.AllBlocked
    }
  }

  fun hasPhoneStatePermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) ==
      PackageManager.PERMISSION_GRANTED

  /** Reads the real live network, SIM, carrier, and preferred_network_mode state from Android. */
  @SuppressLint("MissingPermission")
  fun readLiveStatus(rootChecked: Boolean, rootAvailable: Boolean): LiveNetworkStatus {
    val hasPhonePerm = hasPhoneStatePermission()
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    var isWifi = false
    var isCell = false
    var transportLabel = "Offline"
    try {
      val activeNetwork = cm?.activeNetwork
      val caps = cm?.getNetworkCapabilities(activeNetwork)
      if (caps != null) {
        isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        isCell = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        transportLabel = when {
          isWifi && isCell -> "Wi-Fi + Cellular"
          isWifi -> "Wi-Fi"
          isCell -> "Cellular"
          caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
          caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
          else -> "Connected"
        }
      }
    } catch (_: Throwable) {
      transportLabel = "Unavailable"
    }

    val rawNetworkType = try {
      if (tm != null && (hasPhonePerm || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q)) {
        tm.dataNetworkType
      } else {
        TelephonyManager.NETWORK_TYPE_UNKNOWN
      }
    } catch (_: Throwable) {
      TelephonyManager.NETWORK_TYPE_UNKNOWN
    }

    val activeGeneration = mapNetworkTypeToLabel(rawNetworkType)
    val carrier = try {
      tm?.networkOperatorName?.takeIf { it.isNotBlank() }
        ?: tm?.simOperatorName?.takeIf { it.isNotBlank() }
        ?: ""
    } catch (_: Throwable) {
      ""
    }

    val simStateLabel = try {
      when (tm?.simState) {
        TelephonyManager.SIM_STATE_READY -> "READY"
        TelephonyManager.SIM_STATE_ABSENT -> "ABSENT"
        TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN REQUIRED"
        TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK REQUIRED"
        TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "LOCKED"
        TelephonyManager.SIM_STATE_NOT_READY -> "NOT READY"
        else -> "UNKNOWN"
      }
    } catch (_: Throwable) {
      "UNKNOWN"
    }

    val dataStateLabel = try {
      when (tm?.dataState) {
        TelephonyManager.DATA_CONNECTED -> "CONNECTED"
        TelephonyManager.DATA_CONNECTING -> "CONNECTING"
        TelephonyManager.DATA_DISCONNECTED -> "DISCONNECTED"
        TelephonyManager.DATA_SUSPENDED -> "SUSPENDED"
        else -> "UNKNOWN"
      }
    } catch (_: Throwable) {
      "UNKNOWN"
    }

    val preferredCode = try {
      val value = Settings.Global.getInt(context.contentResolver, "preferred_network_mode", -1)
      if (value >= 0) value else null
    } catch (_: Throwable) {
      null
    }

    val is5gSupported = check5gHardwareSupport(tm)

    val subCount = try {
      if (hasPhonePerm) {
        val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
        sm?.activeSubscriptionInfoCount ?: 0
      } else {
        0
      }
    } catch (_: Throwable) {
      0
    }

    return LiveNetworkStatus(
      activeGeneration = activeGeneration,
      transportLabel = transportLabel,
      isWifiConnected = isWifi,
      isCellularConnected = isCell,
      carrierName = carrier,
      dataStateLabel = dataStateLabel,
      simStateLabel = simStateLabel,
      preferredRilCode = preferredCode,
      is5gSupported = is5gSupported,
      hasPhonePermission = hasPhonePerm,
      isRootAvailable = rootAvailable,
      rootCheckCompleted = rootChecked,
      activeSubIdCount = subCount,
    )
  }

  private fun check5gHardwareSupport(tm: TelephonyManager?): Boolean? {
    if (tm == null) return null
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val method = tm.javaClass.getMethod("getSupportedRadioAccessFamily")
        val bitmask = (method.invoke(tm) as? Number)?.toLong() ?: return null
        val nrBitmask = TelephonyManager.NETWORK_TYPE_BITMASK_NR
        (bitmask and nrBitmask) != 0L
      } else {
        false
      }
    } catch (_: Throwable) {
      null
    }
  }

  @Suppress("DEPRECATION")
  fun mapNetworkTypeToLabel(type: Int): String = when (type) {
    TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
    TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
    TelephonyManager.NETWORK_TYPE_HSPAP -> "3G HSPA+"
    TelephonyManager.NETWORK_TYPE_HSPA -> "3G HSPA"
    TelephonyManager.NETWORK_TYPE_HSDPA -> "3G HSDPA"
    TelephonyManager.NETWORK_TYPE_HSUPA -> "3G HSUPA"
    TelephonyManager.NETWORK_TYPE_UMTS -> "3G UMTS"
    TelephonyManager.NETWORK_TYPE_EVDO_0,
    TelephonyManager.NETWORK_TYPE_EVDO_A,
    TelephonyManager.NETWORK_TYPE_EVDO_B -> "3G EVDO"
    TelephonyManager.NETWORK_TYPE_EHRPD -> "3G eHRPD"
    TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G TD-SCDMA"
    TelephonyManager.NETWORK_TYPE_EDGE -> "2G EDGE"
    TelephonyManager.NETWORK_TYPE_GPRS -> "2G GPRS"
    TelephonyManager.NETWORK_TYPE_CDMA,
    TelephonyManager.NETWORK_TYPE_1xRTT,
    TelephonyManager.NETWORK_TYPE_IDEN -> "2G CDMA"
    TelephonyManager.NETWORK_TYPE_IWLAN -> "IWLAN"
    TelephonyManager.NETWORK_TYPE_GSM -> "2G GSM"
    else -> "Unknown"
  }
}
