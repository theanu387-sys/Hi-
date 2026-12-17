package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.VpnTab
import com.example.ui.VpnViewModel
import com.example.ui.components.CyberBottomNavBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberVpnTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      CyberVpnTheme {
        CyberVpnApp()
      }
    }
  }
}

@Composable
fun CyberVpnApp(viewModel: VpnViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    containerColor = CyberNavy,
    contentWindowInsets = WindowInsets.statusBars,
    bottomBar = {
      CyberBottomNavBar(
        selectedTab = uiState.selectedTab,
        onSelectTab = viewModel::selectTab,
      )
    },
    modifier = Modifier.fillMaxSize(),
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
    ) {
      Crossfade(
        targetState = uiState.selectedTab,
        animationSpec = tween(durationMillis = 200),
        label = "vpn_tab_crossfade",
      ) { tab ->
        when (tab) {
          VpnTab.HOME ->
            HomeScreen(
              uiState = uiState,
              onToggleConnection = viewModel::toggleConnection,
              onOpenServers = { viewModel.selectTab(VpnTab.SERVERS) },
              onOpenSettings = { viewModel.selectTab(VpnTab.SETTINGS) },
            )
          VpnTab.SERVERS ->
            ServersScreen(
              uiState = uiState,
              onSelectServer = { server -> viewModel.selectServer(server, navigateHome = true) },
              onSearchQueryChange = viewModel::updateSearchQuery,
              onSelectRegion = viewModel::selectRegionFilter,
              onNavigateBack = { viewModel.selectTab(VpnTab.HOME) },
            )
          VpnTab.SETTINGS ->
            SettingsScreen(
              uiState = uiState,
              onSelectProtocol = viewModel::setProtocol,
              onToggleKillSwitch = viewModel::setKillSwitch,
              onToggleAutoConnect = viewModel::setAutoConnectUntrusted,
              onToggleDnsShield = viewModel::setDnsShield,
              onToggleSplitTunneling = viewModel::setSplitTunneling,
              onNavigateBack = { viewModel.selectTab(VpnTab.HOME) },
            )
          VpnTab.ACCOUNT ->
            AccountScreen(
              uiState = uiState,
              onResetSessionStats = viewModel::resetSessionStats,
              onNavigateBack = { viewModel.selectTab(VpnTab.HOME) },
            )
        }
      }
    }
  }
}
