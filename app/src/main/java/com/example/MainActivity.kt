package com.example

import android.app.Activity
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.VpnServer
import com.example.model.VpnTab
import com.example.ui.VpnServiceCommand
import com.example.ui.VpnViewModel
import com.example.ui.components.CyberBottomNavBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberVpnTheme
import com.example.vpn.CyberVpnService
import kotlinx.coroutines.launch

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
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var pendingServer by remember { mutableStateOf<VpnServer?>(null) }
  var pendingDnsShield by remember { mutableStateOf(true) }

  val vpnPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
      val server = pendingServer
      if (result.resultCode == Activity.RESULT_OK && server != null) {
        CyberVpnService.startConnect(
          context = context,
          serverName = server.displayName,
          endpointIp = server.endpointIp,
          config = server.config,
          dnsShieldEnabled = pendingDnsShield,
        )
        viewModel.onVpnPermissionOutcome(granted = true, pendingServer = server)
      } else {
        viewModel.onVpnPermissionOutcome(granted = false, pendingServer = server)
      }
      pendingServer = null
    }

  LaunchedEffect(Unit) {
    viewModel.serviceCommands.collect { command ->
      when (command) {
        is VpnServiceCommand.Connect -> {
          val prepareIntent = VpnService.prepare(context)
          if (prepareIntent == null) {
            CyberVpnService.startConnect(
              context = context,
              serverName = command.server.displayName,
              endpointIp = command.server.endpointIp,
              config = command.server.config,
              dnsShieldEnabled = command.dnsShieldEnabled,
            )
            viewModel.onVpnPermissionOutcome(granted = true, pendingServer = command.server)
          } else {
            pendingServer = command.server
            pendingDnsShield = command.dnsShieldEnabled
            vpnPermissionLauncher.launch(prepareIntent)
          }
        }
        VpnServiceCommand.Disconnect -> {
          CyberVpnService.stopDisconnect(context)
        }
      }
    }
  }

  LaunchedEffect(Unit) {
    viewModel.uiMessages.collect { message ->
      snackbarHostState.showSnackbar(
        message = message,
        duration = SnackbarDuration.Short,
      )
    }
  }

  Scaffold(
    containerColor = CyberNavy,
    contentWindowInsets = WindowInsets.statusBars,
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = CyberCard,
          contentColor = CyberTextPrimary,
          actionColor = CyberCyan,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    },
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
              onRefreshServers = { viewModel.refreshServers(isAutoFetch = false) },
              onImportCustomConfig = { name, config -> viewModel.importCustomConfig(name, config) },
              onImportError = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
              onDeleteCustomServer = viewModel::deleteCustomServer,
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
              onImportCustomConfig = { name, config -> viewModel.importCustomConfig(name, config) },
              onImportError = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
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
