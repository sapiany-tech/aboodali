package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ScreenLockPortrait
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SystemInfoCollector
import com.example.data.SystemSnapshot
import com.example.ui.SystemInfoUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.components.StatusPill
import com.example.ui.components.UsageGradientBar
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.WarningAmber

@Composable
fun SystemInfoScreen(
  uiState: SystemInfoUiState,
  collector: SystemInfoCollector,
  onRefresh: () -> Unit,
  onCopySpecs: () -> Unit,
  onRequestPhonePermission: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    when (uiState) {
      SystemInfoUiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = CyanBright)
        }
      }
      is SystemInfoUiState.Ready -> {
        SystemInfoContent(
          snapshot = uiState.snapshot,
          collector = collector,
          onRefresh = onRefresh,
          onCopySpecs = onCopySpecs,
          onRequestPhonePermission = onRequestPhonePermission,
        )
      }
    }
  }
}

@Composable
private fun SystemInfoContent(
  snapshot: SystemSnapshot,
  collector: SystemInfoCollector,
  onRefresh: () -> Unit,
  onCopySpecs: () -> Unit,
  onRequestPhonePermission: () -> Unit,
) {
  val unavailable = stringResource(R.string.lbl_unavailable)
  fun orFallback(value: String): String = value.ifBlank { unavailable }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .widthIn(max = 720.dp),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Top Quick Action Strip
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onRefresh,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("sys_refresh_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, CyanBright.copy(alpha = 0.5f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanBright),
        ) {
          Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.action_refresh), style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
          onClick = onCopySpecs,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("sys_copy_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.55f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
        ) {
          Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.action_copy_info), style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Device Identity
    item {
      GlassCard(accentColor = ElectricBlue) {
        SectionHeader(
          title = stringResource(R.string.sys_device_section),
          icon = Icons.Outlined.Smartphone,
          accentColor = ElectricBlue,
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_manufacturer), orFallback(snapshot.manufacturer))
        SpecRow(stringResource(R.string.lbl_brand), orFallback(snapshot.brand))
        SpecRow(stringResource(R.string.lbl_model), orFallback(snapshot.model))
        SpecRow(stringResource(R.string.lbl_device), orFallback(snapshot.device), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_hardware), orFallback(snapshot.hardware), monospaceValue = true)
      }
    }

    // Android OS & Build
    item {
      GlassCard(accentColor = CyanBright) {
        SectionHeader(
          title = stringResource(R.string.sys_os_section),
          icon = Icons.Outlined.PhoneAndroid,
          accentColor = CyanBright,
          trailing = {
            StatusPill(text = "API ${snapshot.apiLevel}", color = CyanBright)
          },
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_android_version), "Android ${orFallback(snapshot.androidVersion)}")
        SpecRow(stringResource(R.string.lbl_api_level), snapshot.apiLevel.toString(), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_security_patch), orFallback(snapshot.securityPatch), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_build_number), orFallback(snapshot.buildNumber), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_ui_version), orFallback(snapshot.uiVersion))
      }
    }

    // CPU & Architecture
    item {
      GlassCard(accentColor = VioletAccent) {
        SectionHeader(
          title = stringResource(R.string.sys_cpu_section),
          icon = Icons.Outlined.DeveloperBoard,
          accentColor = VioletAccent,
          trailing = {
            StatusPill(text = "${snapshot.cpuCores} Cores", color = VioletAccent)
          },
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_cpu_soc), orFallback(snapshot.socName))
        SpecRow(stringResource(R.string.lbl_cpu_arch), orFallback(snapshot.abis), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_cpu_cores), snapshot.cpuCores.toString(), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_cpu_freq), orFallback(snapshot.cpuFreqRange), monospaceValue = true)
      }
    }

    // RAM Usage Card
    item {
      GlassCard(accentColor = CyanBright) {
        SectionHeader(
          title = stringResource(R.string.sys_memory_section),
          icon = Icons.Outlined.Memory,
          accentColor = CyanBright,
          trailing = {
            val pct = (snapshot.ramUsageFraction * 100).toInt()
            StatusPill(text = "$pct%", color = if (pct > 85) WarningAmber else CyanBright)
          },
        )
        Spacer(Modifier.height(12.dp))
        UsageGradientBar(
          fraction = snapshot.ramUsageFraction,
          startColor = ElectricBlue,
          endColor = CyanBright,
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_ram_total), collector.formatBytes(snapshot.totalRamBytes), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_ram_used), collector.formatBytes(snapshot.usedRamBytes), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_ram_avail), collector.formatBytes(snapshot.availRamBytes), monospaceValue = true)
      }
    }

    // Internal Storage Card
    item {
      GlassCard(accentColor = VioletAccent) {
        SectionHeader(
          title = stringResource(R.string.sys_storage_section),
          icon = Icons.Outlined.SdStorage,
          accentColor = VioletAccent,
          trailing = {
            val pct = (snapshot.storageUsageFraction * 100).toInt()
            StatusPill(text = "$pct%", color = if (pct > 88) WarningAmber else VioletAccent)
          },
        )
        Spacer(Modifier.height(12.dp))
        UsageGradientBar(
          fraction = snapshot.storageUsageFraction,
          startColor = VioletAccent,
          endColor = CyanBright,
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_storage_total), collector.formatBytes(snapshot.totalStorageBytes), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_storage_used), collector.formatBytes(snapshot.usedStorageBytes), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_storage_avail), collector.formatBytes(snapshot.availStorageBytes), monospaceValue = true)
      }
    }

    // Display Metrics
    item {
      GlassCard(accentColor = ElectricBlue) {
        SectionHeader(
          title = stringResource(R.string.sys_display_section),
          icon = Icons.Outlined.ScreenLockPortrait,
          accentColor = ElectricBlue,
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_resolution), orFallback(snapshot.resolutionPx), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_density), orFallback(snapshot.densityDpi), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_refresh_rate), orFallback(snapshot.refreshRateHz), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_screen_size), orFallback(snapshot.screenDiagonalInches), monospaceValue = true)
      }
    }

    // Battery Diagnostics
    item {
      val batteryColor = when {
        snapshot.batteryPercent in 0..20 -> WarningAmber
        snapshot.batteryStatus.equals("Charging", ignoreCase = true) -> SignalGreen
        else -> CyanBright
      }
      GlassCard(accentColor = batteryColor) {
        SectionHeader(
          title = stringResource(R.string.sys_battery_section),
          icon = Icons.Outlined.BatteryChargingFull,
          accentColor = batteryColor,
          trailing = {
            val txt = if (snapshot.batteryPercent >= 0) "${snapshot.batteryPercent}%" else "—"
            StatusPill(text = txt, color = batteryColor)
          },
        )
        if (snapshot.batteryPercent >= 0) {
          Spacer(Modifier.height(12.dp))
          UsageGradientBar(
            fraction = snapshot.batteryPercent / 100f,
            startColor = ElectricBlue,
            endColor = batteryColor,
          )
        }
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_battery_status), orFallback(snapshot.batteryStatus))
        SpecRow(stringResource(R.string.lbl_battery_temp), orFallback(snapshot.batteryTempC), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_battery_voltage), orFallback(snapshot.batteryVoltageMv), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_battery_health), orFallback(snapshot.batteryHealth))
        SpecRow(stringResource(R.string.lbl_battery_tech), orFallback(snapshot.batteryTech))
      }
    }

    // Network & Dual-SIM
    item {
      GlassCard(accentColor = SignalGreen) {
        SectionHeader(
          title = stringResource(R.string.sys_network_section),
          icon = Icons.Outlined.SimCard,
          accentColor = SignalGreen,
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_net_type), orFallback(snapshot.connectionType))
        SpecRow(stringResource(R.string.lbl_cellular_gen), orFallback(snapshot.cellularGeneration))
        SpecRow(stringResource(R.string.lbl_wifi_ssid), orFallback(snapshot.localIp), monospaceValue = true)

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = Color(0x22FFFFFF))
        Spacer(Modifier.height(8.dp))

        if (!snapshot.hasPhonePermission) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.lbl_sim_absent),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            OutlinedButton(
              onClick = onRequestPhonePermission,
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("sys_grant_phone_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, SignalGreen.copy(alpha = 0.5f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalGreen),
            ) {
              Text(stringResource(R.string.action_grant_permission), style = MaterialTheme.typography.labelLarge)
            }
          }
        } else if (snapshot.sims.isEmpty()) {
          Text(
            text = stringResource(R.string.lbl_sim_absent),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        } else {
          snapshot.sims.forEachIndexed { idx, sim ->
            if (idx > 0) {
              Spacer(Modifier.height(8.dp))
              HorizontalDivider(color = Color(0x18FFFFFF))
              Spacer(Modifier.height(8.dp))
            }
            Text(
              text = stringResource(R.string.lbl_sim_slot, sim.slotNumber),
              style = MaterialTheme.typography.labelLarge,
              color = SignalGreen,
            )
            SpecRow(stringResource(R.string.lbl_sim_operator), orFallback(sim.carrierName.ifBlank { sim.displayName }))
            SpecRow(stringResource(R.string.lbl_sim_country), orFallback(sim.countryIso), monospaceValue = true)
            SpecRow(stringResource(R.string.lbl_sim_mcc_mnc), orFallback(sim.mccMnc), monospaceValue = true)
          }
        }
      }
    }

    // Kernel & Firmware
    item {
      GlassCard(accentColor = CyanBright) {
        SectionHeader(
          title = stringResource(R.string.sys_kernel_section),
          icon = Icons.Outlined.Terminal,
          accentColor = CyanBright,
        )
        Spacer(Modifier.height(10.dp))
        SpecRow(stringResource(R.string.lbl_kernel_version), orFallback(snapshot.kernelVersion), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_build_date), orFallback(snapshot.buildDate), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_bootloader), orFallback(snapshot.bootloader), monospaceValue = true)
        SpecRow(stringResource(R.string.lbl_radio_version), orFallback(snapshot.basebandVersion), monospaceValue = true)
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}
