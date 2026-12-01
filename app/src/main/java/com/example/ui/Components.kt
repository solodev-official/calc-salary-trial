package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalPastelPalette

@Composable
fun AppTopHeader(
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(palette.coral),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Calculate,
          contentDescription = stringResource(R.string.cd_app_icon),
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
      Column {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp),
          color = palette.inkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = palette.inkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(999.dp),
      color = palette.mintBadgeBg,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = palette.mintBadgeFg,
          modifier = Modifier.size(12.dp),
        )
        Text(
          text = "Offline",
          style = MaterialTheme.typography.labelSmall,
          color = palette.mintBadgeFg,
        )
      }
    }
  }
}

@Composable
fun ModeSegmentedControl(
  activeTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 520.dp),
      shape = RoundedCornerShape(24.dp),
      color = palette.trackSurface,
    ) {
      Row(
        modifier = Modifier.padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ModeSegmentItem(
          label = stringResource(R.string.mode_calculator),
          icon = Icons.Outlined.Calculate,
          selected = activeTab == AppTab.CALCULATOR,
          testTag = "top_mode_calculator",
          onClick = { onSelectTab(AppTab.CALCULATOR) },
          modifier = Modifier.weight(1f),
        )
        ModeSegmentItem(
          label = stringResource(R.string.mode_salary),
          icon = Icons.Outlined.Payments,
          selected = activeTab == AppTab.SALARY,
          testTag = "top_mode_salary",
          onClick = { onSelectTab(AppTab.SALARY) },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ModeSegmentItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  val bgColor by animateColorAsState(
    targetValue = if (selected) palette.cardSurface else Color.Transparent,
    label = "segment_bg",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) palette.inkPrimary else palette.inkSecondary,
    label = "segment_fg",
  )

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .then(
        if (selected) Modifier.shadow(2.dp, RoundedCornerShape(20.dp), clip = false) else Modifier
      )
      .clip(RoundedCornerShape(20.dp))
      .background(bgColor)
      .clickable(role = Role.Tab, onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun AppBottomNavBar(
  activeTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = palette.cardSurface,
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavPill(
        label = stringResource(R.string.nav_calc),
        icon = if (activeTab == AppTab.CALCULATOR) Icons.Rounded.Calculate else Icons.Outlined.Calculate,
        selected = activeTab == AppTab.CALCULATOR,
        contentDescription = stringResource(R.string.cd_calculator_tab),
        testTag = "bottom_nav_calc",
        onClick = { onSelectTab(AppTab.CALCULATOR) },
      )
      BottomNavPill(
        label = stringResource(R.string.nav_salary),
        icon = if (activeTab == AppTab.SALARY) Icons.Rounded.Payments else Icons.Outlined.Payments,
        selected = activeTab == AppTab.SALARY,
        contentDescription = stringResource(R.string.cd_salary_tab),
        testTag = "bottom_nav_salary",
        onClick = { onSelectTab(AppTab.SALARY) },
      )
      BottomNavPill(
        label = stringResource(R.string.nav_insights),
        icon = if (activeTab == AppTab.INSIGHTS) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
        selected = activeTab == AppTab.INSIGHTS,
        contentDescription = stringResource(R.string.cd_insights_tab),
        testTag = "bottom_nav_insights",
        onClick = { onSelectTab(AppTab.INSIGHTS) },
      )
    }
  }
}

@Composable
private fun BottomNavPill(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val palette = LocalPastelPalette.current
  val bgColor by animateColorAsState(
    targetValue = if (selected) palette.coral else Color.Transparent,
    label = "bottom_pill_bg",
  )
  val fgColor by animateColorAsState(
    targetValue = if (selected) Color.White else palette.inkSecondary,
    label = "bottom_pill_fg",
  )

  Box(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(999.dp))
      .background(bgColor)
      .clickable(role = Role.Tab, onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 10.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = fgColor,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = fgColor,
        maxLines = 1,
      )
    }
  }
}
