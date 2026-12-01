package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.SalaryEngine
import com.example.ui.theme.LocalPastelPalette
import com.example.ui.theme.TabularValueStyle

@Composable
fun InsightsScreen(
  salaryState: SalaryUiState,
  onOpenCalculator: () -> Unit,
  onOpenSalary: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  val breakdown = salaryState.breakdown
  val currency = salaryState.currency
  val scrollState = rememberScrollState()

  val keptFraction = (breakdown.keptPercent.toFloat() / 100f).coerceIn(0f, 1f)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 580.dp)
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.cardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.5f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.insights_header),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.inkPrimary,
          )
          Text(
            text = stringResource(R.string.insights_take_home_ratio),
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkSecondary,
          )

          // Stacked ratio bar
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(22.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(palette.coralSoft),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(keptFraction)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(palette.mintBadgeBg),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "Est. Net Kept (${SalaryEngine.formatPercent(breakdown.keptPercent)})",
                style = MaterialTheme.typography.labelSmall,
                color = palette.netPositiveFg,
              )
              Text(
                text = SalaryEngine.formatCurrency(breakdown.annual.net, currency),
                style = TabularValueStyle,
                color = palette.inkPrimary,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "Est. Tax (${SalaryEngine.formatPercent(breakdown.taxRatePercent)})",
                style = MaterialTheme.typography.labelSmall,
                color = palette.taxNegativeFg,
              )
              Text(
                text = SalaryEngine.formatCurrency(breakdown.annual.tax, currency),
                style = TabularValueStyle,
                color = palette.inkPrimary,
              )
            }
          }
        }
      }

      // On-Device Privacy Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.mintBannerStart,
        border = BorderStroke(1.dp, palette.mintBadgeBg.copy(alpha = 0.7f)),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(palette.mintBadgeBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = palette.mintBadgeFg,
              modifier = Modifier.size(20.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.insights_offline_title),
              style = MaterialTheme.typography.titleSmall,
              color = palette.inkPrimary,
            )
            Text(
              text = stringResource(R.string.insights_offline_body),
              style = MaterialTheme.typography.bodySmall,
              color = palette.inkSecondary,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onOpenCalculator,
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, palette.border),
          contentPadding = PaddingValues(vertical = 12.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Calculate,
            contentDescription = null,
            tint = palette.inkPrimary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            text = stringResource(R.string.insights_open_calculator),
            style = MaterialTheme.typography.labelLarge,
            color = palette.inkPrimary,
          )
        }

        Button(
          onClick = onOpenSalary,
          shape = RoundedCornerShape(999.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.coral,
            contentColor = Color.White,
          ),
          contentPadding = PaddingValues(vertical = 12.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Payments,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            text = stringResource(R.string.insights_open_salary),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
