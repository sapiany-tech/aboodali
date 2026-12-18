package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent

@Composable
fun AboutScreen(
  onDialSecretCode: () -> Unit,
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
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // App Identity Hero Card with Real Generated Icon
      item {
        GlassCard(
          highlighted = true,
          accentColor = CyanBright,
          contentPadding = 24.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(
                  width = 2.dp,
                  brush = Brush.linearGradient(listOf(CyanBright, VioletAccent)),
                  shape = RoundedCornerShape(24.dp),
                ),
            ) {
              Image(
                painter = painterResource(id = R.drawable.ic_network_mode_fg),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
            Spacer(Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.displaySmall,
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.about_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            StatusPill(
              text = stringResource(
                R.string.about_app_version,
                BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE,
              ),
              color = CyanBright,
              icon = Icons.Outlined.Verified,
            )
          }
        }
      }

      // Developer Profile Card (Both Arabic & English exactly as specified)
      item {
        GlassCard(accentColor = ElectricBlue, contentPadding = 20.dp) {
          SectionHeader(
            title = stringResource(R.string.about_title),
            icon = Icons.Outlined.Person,
            accentColor = ElectricBlue,
          )
          Spacer(Modifier.height(14.dp))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(
                Brush.linearGradient(
                  listOf(ElectricBlue.copy(alpha = 0.16f), VioletAccent.copy(alpha = 0.14f)),
                ),
              )
              .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.about_dev_name_ar),
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.about_dev_name_en),
              style = MaterialTheme.typography.titleLarge,
              color = CyanBright,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(
              color = Color(0x28FFFFFF),
              modifier = Modifier.fillMaxWidth(0.75f),
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.about_dev_credit),
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Location Card
      item {
        GlassCard(accentColor = VioletAccent, contentPadding = 18.dp) {
          SectionHeader(
            title = stringResource(R.string.about_location_label),
            icon = Icons.Outlined.LocationOn,
            accentColor = VioletAccent,
          )
          Spacer(Modifier.height(12.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(VioletAccent.copy(alpha = 0.12f))
              .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = VioletAccent,
              modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.about_location_value),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
              )
              Text(
                text = stringResource(R.string.about_location_sub),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }
          }
        }
      }

      // Privacy & Minimal Permissions
      item {
        GlassCard(accentColor = SignalGreen, contentPadding = 18.dp) {
          SectionHeader(
            title = stringResource(R.string.about_privacy_title),
            icon = Icons.Outlined.Shield,
            accentColor = SignalGreen,
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.about_privacy_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Technical Notes + Dialer Test Action
      item {
        GlassCard(accentColor = CyanBright, contentPadding = 18.dp) {
          SectionHeader(
            title = stringResource(R.string.about_tech_title),
            icon = Icons.Rounded.Info,
            accentColor = CyanBright,
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.about_tech_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Spacer(Modifier.height(12.dp))
          OutlinedButton(
            onClick = onDialSecretCode,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("about_test_dialer_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CyanBright.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanBright),
          ) {
            Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              text = "${stringResource(R.string.about_open_dialer_test)} (*#*#4636#*#*)",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}
