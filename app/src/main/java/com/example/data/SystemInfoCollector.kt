package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.content.ContextCompat
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SimCardInfo(
  val slotNumber: Int,
  val displayName: String,
  val carrierName: String,
  val countryIso: String,
  val mccMnc: String,
)

data class SystemSnapshot(
  // Device
  val manufacturer: String = "",
  val brand: String = "",
  val model: String = "",
  val device: String = "",
  val hardware: String = "",
  // OS & Build
  val androidVersion: String = "",
  val apiLevel: Int = 0,
  val securityPatch: String = "",
  val buildNumber: String = "",
  val uiVersion: String = "",
  // CPU
  val socName: String = "",
  val abis: String = "",
  val cpuCores: Int = 0,
  val cpuFreqRange: String = "",
  // RAM
  val totalRamBytes: Long = 0L,
  val availRamBytes: Long = 0L,
  val usedRamBytes: Long = 0L,
  val ramUsageFraction: Float = 0f,
  // Storage
  val totalStorageBytes: Long = 0L,
  val availStorageBytes: Long = 0L,
  val usedStorageBytes: Long = 0L,
  val storageUsageFraction: Float = 0f,
  // Display
  val resolutionPx: String = "",
  val densityDpi: String = "",
  val refreshRateHz: String = "",
  val screenDiagonalInches: String = "",
  // Battery
  val batteryPercent: Int = -1,
  val batteryStatus: String = "",
  val batteryTempC: String = "",
  val batteryVoltageMv: String = "",
  val batteryHealth: String = "",
  val batteryTech: String = "",
  // Network & SIM
  val connectionType: String = "",
  val cellularGeneration: String = "",
  val localIp: String = "",
  val sims: List<SimCardInfo> = emptyList(),
  val hasPhonePermission: Boolean = false,
  // Kernel & Firmware
  val kernelVersion: String = "",
  val buildDate: String = "",
  val bootloader: String = "",
  val basebandVersion: String = "",
)

/**
 * Reads genuine device hardware, OS, memory, storage, display, battery, SIM, and kernel info.
 * Zero mock or fabricated values.
 */
class SystemInfoCollector(
  private val context: Context,
  private val networkController: NetworkModeController,
) {

  suspend fun collect(): SystemSnapshot = withContext(Dispatchers.IO) {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    val hasMemInfo = try {
      am?.getMemoryInfo(memInfo)
      memInfo.totalMem > 0L
    } catch (_: Throwable) {
      false
    }
    val totalRam = if (hasMemInfo) memInfo.totalMem else 0L
    val availRam = if (hasMemInfo) memInfo.availMem else 0L
    val usedRam = (totalRam - availRam).coerceAtLeast(0L)
    val ramFrac = if (totalRam > 0L) (usedRam.toFloat() / totalRam.toFloat()).coerceIn(0f, 1f) else 0f

    val storageStats = readInternalStorage()
    val displayStats = readDisplayMetrics()
    val batteryStats = readBatteryStatus()
    val cpuFreq = readCpuFreqRange()
    val simResult = readSimCards()
    val (connType, cellGen, localIp) = readNetworkSummary()

    val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      Build.VERSION.SECURITY_PATCH.orEmpty()
    } else {
      ""
    }

    val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
        .filter { it.isNotBlank() && it != Build.UNKNOWN }
        .joinToString(" ")
        .ifBlank { readCpuInfoHardware() }
    } else {
      readCpuInfoHardware()
    }

    val buildDate = try {
      SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(Build.TIME))
    } catch (_: Throwable) {
      ""
    }

    val radio = try {
      Build.getRadioVersion().orEmpty().takeIf { it != Build.UNKNOWN }.orEmpty()
    } catch (_: Throwable) {
      ""
    }

    SystemSnapshot(
      manufacturer = Build.MANUFACTURER.orEmpty(),
      brand = Build.BRAND.orEmpty(),
      model = Build.MODEL.orEmpty(),
      device = "${Build.DEVICE} (${Build.PRODUCT})",
      hardware = "${Build.HARDWARE} / ${Build.BOARD}",
      androidVersion = Build.VERSION.RELEASE.orEmpty(),
      apiLevel = Build.VERSION.SDK_INT,
      securityPatch = securityPatch,
      buildNumber = Build.DISPLAY.orEmpty(),
      uiVersion = detectOemUiVersion(),
      socName = soc,
      abis = Build.SUPPORTED_ABIS.joinToString(", "),
      cpuCores = Runtime.getRuntime().availableProcessors(),
      cpuFreqRange = cpuFreq,
      totalRamBytes = totalRam,
      availRamBytes = availRam,
      usedRamBytes = usedRam,
      ramUsageFraction = ramFrac,
      totalStorageBytes = storageStats.first,
      availStorageBytes = storageStats.second,
      usedStorageBytes = (storageStats.first - storageStats.second).coerceAtLeast(0L),
      storageUsageFraction = if (storageStats.first > 0L) {
        ((storageStats.first - storageStats.second).toFloat() / storageStats.first.toFloat()).coerceIn(0f, 1f)
      } else {
        0f
      },
      resolutionPx = displayStats.resolution,
      densityDpi = displayStats.density,
      refreshRateHz = displayStats.refreshRate,
      screenDiagonalInches = displayStats.diagonal,
      batteryPercent = batteryStats.percent,
      batteryStatus = batteryStats.status,
      batteryTempC = batteryStats.tempC,
      batteryVoltageMv = batteryStats.voltageMv,
      batteryHealth = batteryStats.health,
      batteryTech = batteryStats.tech,
      connectionType = connType,
      cellularGeneration = cellGen,
      localIp = localIp,
      sims = simResult.first,
      hasPhonePermission = simResult.second,
      kernelVersion = readKernelVersion(),
      buildDate = buildDate,
      bootloader = Build.BOOTLOADER.orEmpty(),
      basebandVersion = radio,
    )
  }

  private fun readInternalStorage(): Pair<Long, Long> = try {
    val stat = StatFs(Environment.getDataDirectory().path)
    stat.totalBytes to stat.availableBytes
  } catch (_: Throwable) {
    0L to 0L
  }

  private data class DisplayInfo(
    val resolution: String,
    val density: String,
    val refreshRate: String,
    val diagonal: String,
  )

  @Suppress("DEPRECATION")
  private fun readDisplayMetrics(): DisplayInfo {
    return try {
      val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
      val metrics = DisplayMetrics()
      val display = wm.defaultDisplay
      display?.getRealMetrics(metrics)
      val width = metrics.widthPixels
      val height = metrics.heightPixels
      val dpi = metrics.densityDpi
      val refresh = display?.refreshRate ?: 0f
      val xInches = if (metrics.xdpi > 0f) width / metrics.xdpi else 0f
      val yInches = if (metrics.ydpi > 0f) height / metrics.ydpi else 0f
      val diag = sqrt(xInches.toDouble().pow(2.0) + yInches.toDouble().pow(2.0))
      DisplayInfo(
        resolution = if (width > 0 && height > 0) "$width × $height px" else "",
        density = if (dpi > 0) "$dpi dpi (${String.format(Locale.US, "%.2fx", metrics.density)})" else "",
        refreshRate = if (refresh > 0f) "${String.format(Locale.US, "%.0f", refresh)} Hz" else "",
        diagonal = if (diag > 0.5) "${String.format(Locale.US, "%.2f", diag)}\"" else "",
      )
    } catch (_: Throwable) {
      DisplayInfo("", "", "", "")
    }
  }

  private data class BatteryInfo(
    val percent: Int,
    val status: String,
    val tempC: String,
    val voltageMv: String,
    val health: String,
    val tech: String,
  )

  private fun readBatteryStatus(): BatteryInfo {
    return try {
      val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        ?: return BatteryInfo(-1, "", "", "", "", "")
      val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
      val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
      val pct = if (level >= 0 && scale > 0) (level * 100) / scale else -1

      val status = when (intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
        BatteryManager.BATTERY_STATUS_FULL -> "Full"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
        else -> "Unknown"
      }

      val health = when (intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
        BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
        BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
        else -> "Unknown"
      }

      val tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
      val tempC = if (tempRaw != Int.MIN_VALUE) {
        String.format(Locale.US, "%.1f °C", tempRaw / 10.0)
      } else {
        ""
      }

      val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
      val voltageMv = if (voltage > 0) "$voltage mV" else ""
      val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY).orEmpty()

      BatteryInfo(pct, status, tempC, voltageMv, health, tech)
    } catch (_: Throwable) {
      BatteryInfo(-1, "", "", "", "", "")
    }
  }

  private fun readCpuInfoHardware(): String = try {
    val lines = File("/proc/cpuinfo").readLines()
    val hw = lines.firstOrNull { it.startsWith("Hardware", ignoreCase = true) }
      ?.substringAfter(":")?.trim()
    val model = lines.firstOrNull { it.startsWith("model name", ignoreCase = true) }
      ?.substringAfter(":")?.trim()
    hw?.takeIf { it.isNotBlank() } ?: model?.takeIf { it.isNotBlank() } ?: Build.HARDWARE.orEmpty()
  } catch (_: Throwable) {
    Build.HARDWARE.orEmpty()
  }

  private fun readCpuFreqRange(): String {
    var minKhz = Long.MAX_VALUE
    var maxKhz = 0L
    val cores = Runtime.getRuntime().availableProcessors().coerceAtMost(16)
    for (i in 0 until cores) {
      try {
        val minFile = File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_min_freq")
        val maxFile = File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
        if (minFile.canRead()) {
          val v = minFile.readText().trim().toLongOrNull()
          if (v != null && v > 0 && v < minKhz) minKhz = v
        }
        if (maxFile.canRead()) {
          val v = maxFile.readText().trim().toLongOrNull()
          if (v != null && v > maxKhz) maxKhz = v
        }
      } catch (_: Throwable) {
        // Ignore restricted sysfs nodes on newer Android versions.
      }
    }
    return if (maxKhz > 0L) {
      val minGhz = if (minKhz != Long.MAX_VALUE) formatFreq(minKhz) else ""
      val maxGhz = formatFreq(maxKhz)
      if (minGhz.isNotBlank()) "$minGhz – $maxGhz" else maxGhz
    } else {
      ""
    }
  }

  private fun formatFreq(khz: Long): String =
    if (khz >= 1_000_000L) {
      String.format(Locale.US, "%.2f GHz", khz / 1_000_000.0)
    } else {
      "${khz / 1000L} MHz"
    }

  private fun readKernelVersion(): String {
    return try {
      val proc = File("/proc/version")
      if (proc.canRead()) {
        proc.readText().trim().lineSequence().firstOrNull().orEmpty()
      } else {
        System.getProperty("os.version").orEmpty()
      }
    } catch (_: Throwable) {
      System.getProperty("os.version").orEmpty()
    }
  }

  private fun detectOemUiVersion(): String {
    val props = listOf(
      "ro.mi.os.version.name" to "HyperOS",
      "ro.miui.ui.version.name" to "MIUI",
      "ro.build.version.oneui" to "One UI",
      "ro.build.version.emui" to "EMUI",
      "ro.build.version.coloros" to "ColorOS",
      "ro.oxygen.version" to "OxygenOS",
      "ro.build.version.xos" to "XOS",
      "ro.build.version.hios" to "HiOS",
      "ro.build.version.realmeui" to "realme UI",
    )
    for ((key, label) in props) {
      val value = readSystemProperty(key)
      if (value.isNotBlank()) return "$label $value"
    }
    return Build.FINGERPRINT.orEmpty().substringBefore("/").ifBlank { Build.BRAND.orEmpty() }
  }

  private fun readSystemProperty(key: String): String = try {
    val cls = Class.forName("android.os.SystemProperties")
    val get = cls.getMethod("get", String::class.java)
    (get.invoke(null, key) as? String).orEmpty().trim()
  } catch (_: Throwable) {
    ""
  }

  @SuppressLint("MissingPermission")
  private fun readSimCards(): Pair<List<SimCardInfo>, Boolean> {
    val hasPerm = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.READ_PHONE_STATE,
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasPerm) return emptyList<SimCardInfo>() to false

    return try {
      val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
      val subs = sm?.activeSubscriptionInfoList.orEmpty()
      val list = subs.map { info ->
        val mccMnc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          listOfNotNull(info.mccString, info.mncString).joinToString(" / ")
        } else {
          @Suppress("DEPRECATION")
          "${info.mcc} / ${info.mnc}"
        }
        SimCardInfo(
          slotNumber = info.simSlotIndex + 1,
          displayName = info.displayName?.toString().orEmpty(),
          carrierName = info.carrierName?.toString().orEmpty(),
          countryIso = info.countryIso?.uppercase(Locale.US).orEmpty(),
          mccMnc = mccMnc,
        )
      }
      list to true
    } catch (_: Throwable) {
      emptyList<SimCardInfo>() to true
    }
  }

  @SuppressLint("MissingPermission")
  private fun readNetworkSummary(): Triple<String, String, String> {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    val hasPerm = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.READ_PHONE_STATE,
    ) == PackageManager.PERMISSION_GRANTED

    val connType = try {
      val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
      when {
        caps == null -> "Offline"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        else -> "Connected"
      }
    } catch (_: Throwable) {
      "Unknown"
    }

    val cellGen = try {
      if (tm != null && (hasPerm || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q)) {
        networkController.mapNetworkTypeToLabel(tm.dataNetworkType)
      } else {
        "Permission required"
      }
    } catch (_: Throwable) {
      "Unknown"
    }

    val localIp = readLocalIpv4()
    return Triple(connType, cellGen, localIp)
  }

  private fun readLocalIpv4(): String = try {
    NetworkInterface.getNetworkInterfaces()
      ?.toList()
      ?.filter { it.isUp && !it.isLoopback }
      ?.flatMap { it.inetAddresses.toList() }
      ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
      ?.hostAddress
      .orEmpty()
  } catch (_: Throwable) {
    ""
  }

  fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1.0) {
      String.format(Locale.US, "%.2f GB", gb)
    } else {
      val mb = bytes / (1024.0 * 1024.0)
      String.format(Locale.US, "%.0f MB", mb)
    }
  }
}
