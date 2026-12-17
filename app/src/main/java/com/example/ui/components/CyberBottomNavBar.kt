package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.VpnTab
import com.example.ui.theme.CyberBar
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberTextSecondary

private data class NavTabItem(
  val tab: VpnTab,
  val labelRes: Int,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
  val testTag: String,
)

private val NavTabs =
  listOf(
    NavTabItem(
      tab = VpnTab.HOME,
      labelRes = R.string.nav_home,
      activeIcon = Icons.Filled.Home,
      inactiveIcon = Icons.Outlined.Home,
      testTag = "nav_tab_home",
    ),
    NavTabItem(
      tab = VpnTab.SERVERS,
      labelRes = R.string.nav_servers,
      activeIcon = Icons.Rounded.Dns,
      inactiveIcon = Icons.Outlined.Dns,
      testTag = "nav_tab_servers",
    ),
    NavTabItem(
      tab = VpnTab.SETTINGS,
      labelRes = R.string.nav_settings,
      activeIcon = Icons.Filled.Settings,
      inactiveIcon = Icons.Outlined.Settings,
      testTag = "nav_tab_settings",
    ),
    NavTabItem(
      tab = VpnTab.ACCOUNT,
      labelRes = R.string.nav_account,
      activeIcon = Icons.Filled.Person,
      inactiveIcon = Icons.Outlined.Person,
      testTag = "nav_tab_account",
    ),
  )

@Composable
fun CyberBottomNavBar(
  selectedTab: VpnTab,
  onSelectTab: (VpnTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(CyberBar)
        .navigationBarsPadding(),
  ) {
    HorizontalDivider(
      thickness = 1.dp,
      color = CyberCyan.copy(alpha = 0.22f),
    )
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceEvenly,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
      NavTabs.forEach { item ->
        val isSelected = selectedTab == item.tab
        val label = stringResource(item.labelRes)
        val tint = if (isSelected) CyberCyan else CyberTextSecondary
        val interactionSource = remember { MutableInteractionSource() }

        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = CyberCyan),
                role = Role.Tab,
                onClick = { onSelectTab(item.tab) },
              )
              .padding(vertical = 6.dp)
              .testTag(item.testTag),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
              contentDescription = label,
              tint = tint,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = label,
              color = tint,
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                ),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
