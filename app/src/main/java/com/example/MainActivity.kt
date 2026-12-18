package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LanguagePreferences
import com.example.data.localizedContext
import com.example.ui.AppDestination
import com.example.ui.MainViewModel
import com.example.ui.components.techAtmosphereBackground
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.NetworkModeScreen
import com.example.ui.screens.SystemInfoScreen
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NetworkModeTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      val vm: MainViewModel = viewModel()
      val langCode by vm.languageCode.collectAsStateWithLifecycle()
      val baseContext = LocalContext.current
      val localizedCtx = remember(baseContext, langCode) {
        baseContext.localizedContext(langCode)
      }
      val isArabic = langCode == LanguagePreferences.LANG_AR

      CompositionLocalProvider(
        LocalResources provides localizedCtx.resources,
        LocalConfiguration provides localizedCtx.resources.configuration,
        LocalActivityResultRegistryOwner provides this@MainActivity,
        LocalOnBackPressedDispatcherOwner provides this@MainActivity,
      ) {
        NetworkModeTheme(isArabic = isArabic) {
          NetworkModeAppShell(
            viewModel = vm,
            isArabic = isArabic,
            localizedContext = localizedCtx,
          )
        }
      }
    }
  }
}

private data class NavTabItem(
  val destination: AppDestination,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NAV_TABS = listOf(
  NavTabItem(
    destination = AppDestination.NETWORK,
    labelRes = R.string.nav_network,
    selectedIcon = Icons.Rounded.SignalCellularAlt,
    unselectedIcon = Icons.Outlined.SignalCellularAlt,
    testTag = "nav_tab_network",
  ),
  NavTabItem(
    destination = AppDestination.SYSTEM,
    labelRes = R.string.nav_system,
    selectedIcon = Icons.Rounded.Memory,
    unselectedIcon = Icons.Outlined.Memory,
    testTag = "nav_tab_system",
  ),
  NavTabItem(
    destination = AppDestination.ABOUT,
    labelRes = R.string.nav_about,
    selectedIcon = Icons.Rounded.Info,
    unselectedIcon = Icons.Outlined.Info,
    testTag = "nav_tab_about",
  ),
)

@Composable
private fun NetworkModeAppShell(
  viewModel: MainViewModel,
  isArabic: Boolean,
  localizedContext: Context,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  // Handle back press on secondary tabs to return to Network Mode home
  BackHandler(enabled = uiState.currentDestination != AppDestination.NETWORK) {
    viewModel.selectDestination(AppDestination.NETWORK)
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    viewModel.onPermissionResultChanged()
    if (granted) {
      Toast.makeText(
        localizedContext,
        localizedContext.getString(R.string.permission_phone_granted),
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  val onCopySpecs: () -> Unit = {
    val summary = viewModel.buildClipboardSummary()
    if (summary.isNotBlank()) {
      val cm = localizedContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      cm?.setPrimaryClip(ClipData.newPlainText("Network Mode System Info", summary))
      Toast.makeText(
        localizedContext,
        localizedContext.getString(R.string.copied_to_clipboard),
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .techAtmosphereBackground(),
  ) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
          containerColor = Color(0xCC060D1D),
        ) {
          Spacer(Modifier.height(16.dp))
          NAV_TABS.forEach { tab ->
            val selected = uiState.currentDestination == tab.destination
            NavigationRailItem(
              selected = selected,
              onClick = { viewModel.selectDestination(tab.destination) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = { Text(stringResource(tab.labelRes)) },
              modifier = Modifier.testTag(tab.testTag),
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = CyanBright,
                selectedTextColor = CyanBright,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = ElectricBlue.copy(alpha = 0.24f),
              ),
            )
          }
        }
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          AppTopBar(
            destination = uiState.currentDestination,
            isArabic = isArabic,
            onToggleLanguage = viewModel::toggleLanguage,
            onRefresh = viewModel::refreshAll,
          )
          DestinationContent(
            viewModel = viewModel,
            destination = uiState.currentDestination,
            uiState = uiState,
            onRequestPhonePermission = { permissionLauncher.launch(Manifest.permission.READ_PHONE_STATE) },
            onCopySpecs = onCopySpecs,
            modifier = Modifier
              .weight(1f)
              .windowInsetsPadding(WindowInsets.navigationBars),
          )
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
          AppTopBar(
            destination = uiState.currentDestination,
            isArabic = isArabic,
            onToggleLanguage = viewModel::toggleLanguage,
            onRefresh = viewModel::refreshAll,
          )
        },
        bottomBar = {
          Surface(
            color = Color(0xE6060D1E),
            border = BorderStroke(1.dp, Color(0x2238BDF8)),
          ) {
            NavigationBar(
              containerColor = Color.Transparent,
              windowInsets = WindowInsets.navigationBars,
            ) {
              NAV_TABS.forEach { tab ->
                val selected = uiState.currentDestination == tab.destination
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectDestination(tab.destination) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(tab.labelRes),
                      maxLines = 1,
                    )
                  },
                  modifier = Modifier.testTag(tab.testTag),
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CyanBright,
                    selectedTextColor = CyanBright,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = ElectricBlue.copy(alpha = 0.24f),
                  ),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        DestinationContent(
          viewModel = viewModel,
          destination = uiState.currentDestination,
          uiState = uiState,
          onRequestPhonePermission = { permissionLauncher.launch(Manifest.permission.READ_PHONE_STATE) },
          onCopySpecs = onCopySpecs,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun AppTopBar(
  destination: AppDestination,
  isArabic: Boolean,
  onToggleLanguage: () -> Unit,
  onRefresh: () -> Unit,
) {
  val title = when (destination) {
    AppDestination.NETWORK -> stringResource(R.string.app_name)
    AppDestination.SYSTEM -> stringResource(R.string.sys_title)
    AppDestination.ABOUT -> stringResource(R.string.about_title)
  }
  val subtitle = when (destination) {
    AppDestination.NETWORK -> if (isArabic) "التحكم في أنماط الشبكة" else "Cellular Radio Controller"
    AppDestination.SYSTEM -> stringResource(R.string.sys_subtitle)
    AppDestination.ABOUT -> stringResource(R.string.about_subtitle)
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(Color(0x99060D1E))
      .windowInsetsPadding(WindowInsets.statusBars)
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary,
        maxLines = 1,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = CyanBright,
        maxLines = 1,
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(
        onClick = onRefresh,
        modifier = Modifier.testTag("top_refresh_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.action_refresh),
          tint = CyanBright,
          modifier = Modifier.size(22.dp),
        )
      }

      Surface(
        onClick = onToggleLanguage,
        modifier = Modifier
          .testTag("language_toggle_button"),
        shape = RoundedCornerShape(50),
        color = ElectricBlue.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, CyanBright.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Language,
            contentDescription = stringResource(R.string.toggle_language),
            tint = CyanBright,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (isArabic) "EN" else "عربي",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun DestinationContent(
  viewModel: MainViewModel,
  destination: AppDestination,
  uiState: com.example.ui.MainUiState,
  onRequestPhonePermission: () -> Unit,
  onCopySpecs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Crossfade(
    targetState = destination,
    animationSpec = tween(durationMillis = 220),
    modifier = modifier,
    label = "destination_crossfade",
  ) { current ->
    when (current) {
      AppDestination.NETWORK -> NetworkModeScreen(
        liveStatus = uiState.liveNetwork,
        isExecuting = uiState.isExecutingMode,
        lastOutcome = uiState.lastOutcome,
        onSelectMode = viewModel::onModeSelected,
        onOpenTestingMenu = viewModel::openTestingMenu,
        onOpenOfficialSettings = viewModel::openOfficialSettings,
        onDialSecretCode = viewModel::openSecretCodeDialer,
        onRequestPhonePermission = onRequestPhonePermission,
        onRefresh = viewModel::refreshAll,
      )
      AppDestination.SYSTEM -> SystemInfoScreen(
        uiState = uiState.systemInfoState,
        collector = viewModel.systemCollector,
        onRefresh = viewModel::refreshSystemInfo,
        onCopySpecs = onCopySpecs,
        onRequestPhonePermission = onRequestPhonePermission,
      )
      AppDestination.ABOUT -> AboutScreen(
        onDialSecretCode = viewModel::openSecretCodeDialer,
      )
    }
  }
}
