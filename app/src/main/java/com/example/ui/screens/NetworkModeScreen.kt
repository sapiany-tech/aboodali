package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NetworkCell
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalCellularConnectedNoInternet0Bar
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LiveNetworkStatus
import com.example.data.NetworkModeSpec
import com.example.data.SwitchOutcome
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SignalRadarPulse
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.WarningAmber

@Composable
fun NetworkModeScreen(
  liveStatus: LiveNetworkStatus,
  isExecuting: Boolean,
  lastOutcome: SwitchOutcome?,
  onSelectMode: (NetworkModeSpec) -> Unit,
  onOpenTestingMenu: () -> Unit,
  onOpenOfficialSettings: () -> Unit,
  onDialSecretCode: () -> Unit,
  onRequestPhonePermission: () -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Status Card
      item {
        HeroNetworkStatusCard(
          liveStatus = liveStatus,
          isExecuting = isExecuting,
          onRefresh = onRefresh,
        )
      }

      // Optional Phone Permission Prompt Card (clean, non-blocking)
      if (!liveStatus.hasPhonePermission) {
        item {
          PermissionPromptCard(onRequestPhonePermission = onRequestPhonePermission)
        }
      }

      // Execution Result Banner
      item {
        AnimatedVisibility(visible = lastOutcome != null) {
          lastOutcome?.let { outcome ->
            ExecutionStatusBanner(outcome = outcome)
          }
        }
      }

      // Network Mode Selection Grid
      item {
        SectionHeader(
          title = stringResource(R.string.section_select_mode),
          icon = Icons.Outlined.Tune,
          accentColor = CyanBright,
        )
      }

      val modes = NetworkModeSpec.entries
      val pairs = modes.chunked(2)
      items(pairs.size) { rowIndex ->
        val rowModes = pairs[rowIndex]
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          rowModes.forEach { mode ->
            val isSelected = liveStatus.preferredRilCode == mode.rilCode
            NetworkModeCard(
              mode = mode,
              isSelected = isSelected,
              is5gSupported = liveStatus.is5gSupported,
              isExecuting = isExecuting,
              onClick = { onSelectMode(mode) },
              modifier = Modifier.weight(1f),
            )
          }
          if (rowModes.size == 1) {
            Spacer(Modifier.weight(1f))
          }
        }
      }

      // Quick Access & Fallback Tools
      item {
        SectionHeader(
          title = stringResource(R.string.section_quick_tools),
          icon = Icons.Rounded.ElectricBolt,
          accentColor = VioletAccent,
        )
      }

      item {
        GlassCard(accentColor = VioletAccent) {
          Text(
            text = stringResource(R.string.section_fallback_note),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Spacer(Modifier.height(14.dp))

          Button(
            onClick = onOpenTestingMenu,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("open_testing_menu_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ElectricBlue,
              contentColor = TextPrimary,
            ),
          ) {
            Icon(
              imageVector = Icons.Rounded.NetworkCheck,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.action_open_testing_menu),
              style = MaterialTheme.typography.labelLarge,
            )
          }

          Spacer(Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onDialSecretCode,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .testTag("dial_secret_code_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, CyanBright.copy(alpha = 0.55f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanBright),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Dialpad,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "*#*#4636#*#*",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            }

            OutlinedButton(
              onClick = onOpenOfficialSettings,
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .testTag("open_network_settings_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, VioletAccent.copy(alpha = 0.55f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_open_network_settings),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun HeroNetworkStatusCard(
  liveStatus: LiveNetworkStatus,
  isExecuting: Boolean,
  onRefresh: () -> Unit,
) {
  val activeLabel = when {
    liveStatus.activeGeneration != "Unknown" -> liveStatus.activeGeneration
    liveStatus.isWifiConnected -> stringResource(R.string.network_mode_wifi)
    else -> stringResource(R.string.network_mode_unknown)
  }
  val hasActiveSignal = liveStatus.isCellularConnected || liveStatus.isWifiConnected
  val accentColor = when {
    liveStatus.activeGeneration.contains("5G") -> VioletAccent
    liveStatus.activeGeneration.contains("4G") -> CyanBright
    liveStatus.isWifiConnected -> ElectricBlue
    else -> WarningAmber
  }

  GlassCard(
    highlighted = true,
    accentColor = accentColor,
    contentPadding = 18.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.network_hero_label),
          style = MaterialTheme.typography.labelMedium,
          color = accentColor,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = activeLabel,
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatusPill(
            text = liveStatus.transportLabel,
            color = if (hasActiveSignal) SignalGreen else WarningAmber,
            icon = if (liveStatus.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.SignalCellularAlt,
          )
          liveStatus.preferredRilCode?.let { ril ->
            StatusPill(
              text = stringResource(R.string.mode_ril_badge, ril),
              color = CyanBright,
            )
          }
        }
      }

      Spacer(Modifier.width(12.dp))

      Box(
        modifier = Modifier
          .size(78.dp)
          .clip(RoundedCornerShape(40.dp))
          .clickable(onClick = onRefresh)
          .testTag("hero_refresh_radar"),
        contentAlignment = Alignment.Center,
      ) {
        SignalRadarPulse(
          isActive = hasActiveSignal,
          accentColor = accentColor,
          modifier = Modifier.fillMaxSize(),
        )
        if (isExecuting) {
          CircularProgressIndicator(
            modifier = Modifier.size(26.dp),
            color = NavyAbyss,
            strokeWidth = 2.5.dp,
          )
        } else {
          Icon(
            imageVector = if (hasActiveSignal) Icons.Rounded.SignalCellular4Bar else Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.action_refresh),
            tint = NavyAbyss,
            modifier = Modifier.size(26.dp),
          )
        }
      }
    }

    Spacer(Modifier.height(14.dp))

    // Key live telemetry strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0x28040B1A))
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      MiniStat(
        label = stringResource(R.string.network_carrier_label),
        value = liveStatus.carrierName.ifBlank { "—" },
        modifier = Modifier.weight(1f),
      )
      MiniStat(
        label = stringResource(R.string.network_data_state_label),
        value = liveStatus.dataStateLabel.ifBlank { "—" },
        modifier = Modifier.weight(1f),
      )
      MiniStat(
        label = stringResource(R.string.network_sim_state_label),
        value = liveStatus.simStateLabel.ifBlank { "—" },
        modifier = Modifier.weight(0.9f),
      )
    }

    Spacer(Modifier.height(12.dp))

    // Root vs Standard execution indicator
    val rootColor = if (liveStatus.isRootAvailable) SignalGreen else ElectricBlue
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(rootColor.copy(alpha = 0.12f))
        .padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (liveStatus.isRootAvailable) Icons.Rounded.Security else Icons.Outlined.Lock,
        contentDescription = null,
        tint = rootColor,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(10.dp))
      Column {
        Text(
          text = stringResource(
            if (liveStatus.isRootAvailable) R.string.network_root_active else R.string.network_root_inactive,
          ),
          style = MaterialTheme.typography.labelLarge,
          color = rootColor,
        )
        Text(
          text = stringResource(
            if (liveStatus.isRootAvailable) R.string.network_root_desc else R.string.network_non_root_desc,
          ),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
private fun MiniStat(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.padding(end = 6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = TextTertiary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun NetworkModeCard(
  mode: NetworkModeSpec,
  isSelected: Boolean,
  is5gSupported: Boolean?,
  isExecuting: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accentColor = when (mode) {
    NetworkModeSpec.ONLY_2G -> WarningAmber
    NetworkModeSpec.ONLY_3G -> ElectricBlue
    NetworkModeSpec.ONLY_4G -> CyanBright
    NetworkModeSpec.ONLY_5G -> VioletAccent
    NetworkModeSpec.AUTO_2G_3G_4G -> SignalGreen
    NetworkModeSpec.AUTO_2G_3G_4G_5G -> VioletAccent
  }
  val icon: ImageVector = when (mode) {
    NetworkModeSpec.ONLY_2G -> Icons.Rounded.SignalCellularConnectedNoInternet0Bar
    NetworkModeSpec.ONLY_3G -> Icons.Outlined.NetworkCell
    NetworkModeSpec.ONLY_4G -> Icons.Rounded.SignalCellular4Bar
    NetworkModeSpec.ONLY_5G -> Icons.Rounded.ElectricBolt
    NetworkModeSpec.AUTO_2G_3G_4G,
    NetworkModeSpec.AUTO_2G_3G_4G_5G -> Icons.Rounded.AutoMode
  }

  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(enabled = !isExecuting, onClick = onClick)
      .testTag("mode_card_${mode.rilCode}"),
    shape = RoundedCornerShape(18.dp),
    color = if (isSelected) accentColor.copy(alpha = 0.16f) else Color(0xCC0D1B36),
    border = BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) accentColor else Color(0x2838BDF8),
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 128.dp)
        .padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
              Brush.linearGradient(
                colors = listOf(accentColor.copy(alpha = 0.28f), NavyElevated),
              ),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(21.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = accentColor.copy(alpha = 0.16f),
        ) {
          Text(
            text = stringResource(R.string.mode_ril_badge, mode.rilCode),
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      Column {
        Text(
          text = stringResource(mode.titleRes),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Text(
          text = stringResource(mode.subtitleRes),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (mode.requires5gHardware && is5gSupported == false) {
          Spacer(Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.mode_5g_unsupported),
            style = MaterialTheme.typography.labelSmall,
            color = WarningAmber,
            maxLines = 2,
          )
        }
      }
    }
  }
}

@Composable
private fun PermissionPromptCard(
  onRequestPhonePermission: () -> Unit,
) {
  GlassCard(accentColor = ElectricBlue, contentPadding = 14.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.SimCard,
        contentDescription = null,
        tint = CyanBright,
        modifier = Modifier.size(24.dp),
      )
      Text(
        text = stringResource(R.string.permission_phone_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(Modifier.height(10.dp))
    Button(
      onClick = onRequestPhonePermission,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .testTag("grant_phone_permission_button"),
      shape = RoundedCornerShape(12.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = CyanBright.copy(alpha = 0.2f),
        contentColor = CyanBright,
      ),
      border = BorderStroke(1.dp, CyanBright.copy(alpha = 0.5f)),
    ) {
      Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.action_grant_permission),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@Composable
private fun ExecutionStatusBanner(outcome: SwitchOutcome) {
  val (icon, color, message) = when (outcome) {
    is SwitchOutcome.RootApplied -> Triple(
      Icons.Rounded.CheckCircle,
      SignalGreen,
      stringResource(R.string.result_root_success, stringResource(outcome.mode.titleRes), outcome.mode.rilCode),
    )
    is SwitchOutcome.RootFailedFallback -> Triple(
      Icons.Rounded.WarningAmber,
      WarningAmber,
      stringResource(R.string.result_root_failed, outcome.reason),
    )
    is SwitchOutcome.HiddenMenuOpened -> Triple(
      Icons.Rounded.CheckCircle,
      CyanBright,
      stringResource(R.string.result_intent_opened, outcome.componentName),
    )
    is SwitchOutcome.SettingsFallbackOpened -> Triple(
      Icons.Outlined.Info,
      ElectricBlue,
      stringResource(R.string.result_fallback_settings),
    )
    SwitchOutcome.DialerOpened -> Triple(
      Icons.Rounded.Dialpad,
      VioletAccent,
      stringResource(R.string.result_dialer_opened),
    )
    SwitchOutcome.AllBlocked -> Triple(
      Icons.Rounded.WarningAmber,
      WarningAmber,
      stringResource(R.string.result_all_blocked),
    )
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("execution_status_banner"),
    shape = RoundedCornerShape(14.dp),
    color = color.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.section_execution_log),
          style = MaterialTheme.typography.labelSmall,
          color = color,
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )
      }
    }
  }
}
