package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ServerRegion
import com.example.model.VpnServer
import com.example.model.VpnUiState
import com.example.ui.components.ServerFlagIcon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCardBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberNavy
import com.example.ui.theme.CyberPillSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.MonoBadgeStyle

@Composable
fun ServersScreen(
  uiState: VpnUiState,
  onSelectServer: (VpnServer) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSelectRegion: (ServerRegion) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBack)

  val filteredServers =
    remember(uiState.servers, uiState.searchQuery, uiState.selectedRegion) {
      uiState.servers.filter { server ->
        val matchesRegion =
          uiState.selectedRegion == ServerRegion.ALL || server.region == uiState.selectedRegion
        val query = uiState.searchQuery.trim()
        val matchesQuery =
          query.isEmpty() ||
            server.displayName.contains(query, ignoreCase = true) ||
            server.country.contains(query, ignoreCase = true) ||
            server.city.contains(query, ignoreCase = true)
        matchesRegion && matchesQuery
      }
    }

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize().background(CyberNavy),
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .padding(horizontal = 20.dp),
    ) {
      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.servers_title),
        color = CyberTextPrimary,
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "${uiState.servers.size} encrypted nodes online",
        color = CyberTextSecondary,
        style = MaterialTheme.typography.bodyMedium,
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchQueryChange,
        singleLine = true,
        placeholder = {
          Text(
            text = stringResource(R.string.servers_search_hint),
            color = CyberTextSecondary,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = CyberCyan,
          )
        },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search",
                tint = CyberTextSecondary,
              )
            }
          }
        },
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberCyan,
            unfocusedBorderColor = CyberCardBorder,
            focusedContainerColor = CyberCard,
            unfocusedContainerColor = CyberCard,
            focusedTextColor = CyberTextPrimary,
            unfocusedTextColor = CyberTextPrimary,
            cursorColor = CyberCyan,
          ),
        modifier = Modifier.fillMaxWidth().testTag("server_search_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      ) {
        ServerRegion.entries.forEach { region ->
          val selected = uiState.selectedRegion == region
          FilterChip(
            selected = selected,
            onClick = { onSelectRegion(region) },
            label = { Text(text = region.label) },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = CyberPillSurface,
                labelColor = CyberTextSecondary,
                selectedContainerColor = CyberCyan.copy(alpha = 0.16f),
                selectedLabelColor = CyberCyan,
              ),
            border =
              FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = CyberCardBorder,
                selectedBorderColor = CyberCyan,
              ),
            modifier = Modifier.testTag("region_chip_${region.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (filteredServers.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Rounded.Dns,
              contentDescription = null,
              tint = CyberCyan.copy(alpha = 0.6f),
              modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No matching servers",
              color = CyberTextPrimary,
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Try clearing the search query or switching regions.",
              color = CyberTextSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filteredServers, key = { it.id }) { server ->
            val isSelected = server.id == uiState.selectedServer.id
            ServerListItemCard(
              server = server,
              isSelected = isSelected,
              onClick = { onSelectServer(server) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ServerListItemCard(
  server: VpnServer,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val pingColor = if (server.latencyMs <= 30) CyberGreen else if (server.latencyMs <= 55) CyberCyan else CyberAmber
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = CyberCard,
    border =
      BorderStroke(
        width = if (isSelected) 1.5.dp else 1.dp,
        color = if (isSelected) CyberCyan else CyberCardBorder,
      ),
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("server_item_${server.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      ServerFlagIcon(flagCode = server.flagCode, size = 38.dp)

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = server.displayName,
          color = CyberTextPrimary,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          LinearProgressIndicator(
            progress = { server.loadPercent / 100f },
            color = CyberCyan,
            trackColor = CyberPillSurface,
            modifier = Modifier.width(64.dp).height(4.dp).clip(CircleShape),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${server.loadPercent}% load",
            color = CyberTextSecondary,
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${server.latencyMs} ms",
          color = pingColor,
          style = MonoBadgeStyle.copy(fontSize = 13.sp, letterSpacing = 0.2.sp),
        )
        if (isSelected) {
          Spacer(modifier = Modifier.height(4.dp))
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Selected server",
            tint = CyberCyan,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
