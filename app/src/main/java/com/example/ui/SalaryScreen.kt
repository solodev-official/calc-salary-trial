package com.example.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.CurrencyOption
import com.example.engine.PayPeriod
import com.example.engine.PeriodFigures
import com.example.engine.SalaryEngine
import com.example.ui.theme.LocalPastelPalette
import com.example.ui.theme.TabularHeroMedium
import com.example.ui.theme.TabularValueStyle
import java.math.BigDecimal

@Composable
fun SalaryScreen(
  state: SalaryUiState,
  onAmountChange: (String) -> Unit,
  onPeriodSelected: (PayPeriod) -> Unit,
  onCurrencySelected: (CurrencyOption) -> Unit,
  onStepHours: (Int) -> Unit,
  onHoursChange: (String) -> Unit,
  onStepWeeks: (Int) -> Unit,
  onWeeksChange: (String) -> Unit,
  onTaxRateSelected: (BigDecimal) -> Unit,
  onTaxRateChange: (String) -> Unit,
  onCopySummary: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  val scrollState = rememberScrollState()
  val breakdown = state.breakdown
  val currency = state.currency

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
      // Compensation Basis Input Card
      CompensationBasisCard(
        state = state,
        onAmountChange = onAmountChange,
        onPeriodSelected = onPeriodSelected,
        onCurrencySelected = onCurrencySelected,
        onStepHours = onStepHours,
        onHoursChange = onHoursChange,
        onStepWeeks = onStepWeeks,
        onWeeksChange = onWeeksChange,
        onTaxRateSelected = onTaxRateSelected,
        onTaxRateChange = onTaxRateChange,
      )

      // Validation warning if any input is out of range
      if (!breakdown.isValid && breakdown.validationMessage != null) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = palette.keyAcBg,
        ) {
          Text(
            text = breakdown.validationMessage,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.keyAcFg,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      // Peach Net Take-Home Hero Card with Mint Green Kept Badge
      NetTakeHomeHeroCard(state = state)

      // Pay-Period Breakdown (Annual, Monthly, Weekly, Hourly)
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.salary_period_breakdown),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.inkPrimary,
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = palette.trackSurface,
          ) {
            Text(
              text = "${SalaryEngine.formatInteger(breakdown.annualHours)} hrs/yr",
              style = MaterialTheme.typography.labelSmall,
              color = palette.inkSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        PeriodBreakdownRow(
          title = stringResource(R.string.salary_period_annual),
          figures = breakdown.annual,
          currency = currency,
          icon = Icons.Outlined.DateRange,
          iconBg = palette.periodAnnualBg,
          iconFg = palette.periodAnnualFg,
          testTag = "period_row_annual",
        )
        PeriodBreakdownRow(
          title = stringResource(R.string.salary_period_monthly_row),
          figures = breakdown.monthly,
          currency = currency,
          icon = Icons.Outlined.CalendarMonth,
          iconBg = palette.periodMonthlyBg,
          iconFg = palette.periodMonthlyFg,
          testTag = "period_row_monthly",
        )
        PeriodBreakdownRow(
          title = stringResource(R.string.salary_period_weekly_row),
          figures = breakdown.weekly,
          currency = currency,
          icon = Icons.Outlined.Payments,
          iconBg = palette.periodWeeklyBg,
          iconFg = palette.periodWeeklyFg,
          testTag = "period_row_weekly",
        )
        PeriodBreakdownRow(
          title = stringResource(R.string.salary_period_hourly_row),
          figures = breakdown.hourly,
          currency = currency,
          icon = Icons.Outlined.Schedule,
          iconBg = palette.periodHourlyBg,
          iconFg = palette.periodHourlyFg,
          testTag = "period_row_hourly",
        )
      }

      // Estimate Assumptions Info Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.innerSurface,
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.6f)),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(palette.coral),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.salary_disclaimer_title),
              style = MaterialTheme.typography.labelSmall,
              color = palette.coralDeep,
            )
            Text(
              text = stringResource(R.string.salary_disclaimer_body),
              style = MaterialTheme.typography.bodySmall,
              color = palette.inkSecondary,
            )
          }
        }
      }

      // Copy Breakdown Action
      Button(
        onClick = onCopySummary,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = palette.coral,
          contentColor = Color.White,
        ),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("btn_copy_salary"),
      ) {
        Icon(
          imageVector = Icons.Outlined.ContentCopy,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.salary_copy_breakdown),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun CompensationBasisCard(
  state: SalaryUiState,
  onAmountChange: (String) -> Unit,
  onPeriodSelected: (PayPeriod) -> Unit,
  onCurrencySelected: (CurrencyOption) -> Unit,
  onStepHours: (Int) -> Unit,
  onHoursChange: (String) -> Unit,
  onStepWeeks: (Int) -> Unit,
  onWeeksChange: (String) -> Unit,
  onTaxRateSelected: (BigDecimal) -> Unit,
  onTaxRateChange: (String) -> Unit,
) {
  val palette = LocalPastelPalette.current
  var currencyMenuExpanded by remember { mutableStateOf(false) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = palette.cardSurface,
    shadowElevation = 2.dp,
    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Card Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.AccountBalanceWallet,
            contentDescription = null,
            tint = palette.coral,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.salary_compensation_basis),
            style = MaterialTheme.typography.labelMedium,
            color = palette.inkPrimary,
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = palette.keyPercentBg,
        ) {
          Text(
            text = stringResource(R.string.salary_estimate_badge),
            style = MaterialTheme.typography.labelSmall,
            color = palette.keyPercentFg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      // Gross Pay Input Inner Container
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.innerSurface,
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.salary_gross_pay_input),
              style = MaterialTheme.typography.labelSmall,
              color = palette.inkSecondary,
            )

            Box {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.cardSurface,
                shadowElevation = 1.dp,
                modifier = Modifier
                  .heightIn(min = 40.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .clickable(role = Role.DropdownList) { currencyMenuExpanded = true }
                  .testTag("currency_selector"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "${state.currency.symbol.trim()} ${state.currency.code}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkPrimary,
                  )
                  Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_currency),
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }

              DropdownMenu(
                expanded = currencyMenuExpanded,
                onDismissRequest = { currencyMenuExpanded = false },
              ) {
                CurrencyOption.entries.forEach { option ->
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = "${option.symbol.trim()}  ${option.code}",
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    },
                    onClick = {
                      currencyMenuExpanded = false
                      onCurrencySelected(option)
                    },
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = state.currency.symbol,
              style = TabularHeroMedium.copy(fontSize = 26.sp),
              color = palette.coralDeep,
            )
            BasicTextField(
              value = state.amountText,
              onValueChange = onAmountChange,
              singleLine = true,
              textStyle = TabularHeroMedium.copy(
                fontSize = 32.sp,
                color = palette.inkPrimary,
              ),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              cursorBrush = SolidColor(palette.coral),
              modifier = Modifier
                .weight(1f)
                .testTag("salary_amount_input"),
              decorationBox = { innerTextField ->
                if (state.amountText.isEmpty()) {
                  Text(
                    text = "0",
                    style = TabularHeroMedium.copy(fontSize = 32.sp),
                    color = palette.inkMuted,
                  )
                }
                innerTextField()
              },
            )
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = palette.trackSurface,
            ) {
              Text(
                text = stringResource(R.string.salary_base_label),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      // Yearly / Monthly / Hourly Segmented Selector (Coral selected pill!)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(999.dp),
        color = palette.trackSurface,
      ) {
        Row(
          modifier = Modifier.padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          PayPeriodPill(
            label = stringResource(R.string.salary_period_yearly),
            selected = state.period == PayPeriod.YEARLY,
            testTag = "period_tab_yearly",
            onClick = { onPeriodSelected(PayPeriod.YEARLY) },
            modifier = Modifier.weight(1f),
          )
          PayPeriodPill(
            label = stringResource(R.string.salary_period_monthly),
            selected = state.period == PayPeriod.MONTHLY,
            testTag = "period_tab_monthly",
            onClick = { onPeriodSelected(PayPeriod.MONTHLY) },
            modifier = Modifier.weight(1f),
          )
          PayPeriodPill(
            label = stringResource(R.string.salary_period_hourly),
            selected = state.period == PayPeriod.HOURLY,
            testTag = "period_tab_hourly",
            onClick = { onPeriodSelected(PayPeriod.HOURLY) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Hours/Week and Weeks/Year Steppers + Editable Inputs
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AssumptionStepperBox(
          label = stringResource(R.string.salary_hours_per_week),
          valueText = state.hoursPerWeekText,
          onValueChange = onHoursChange,
          onDecrement = { onStepHours(-1) },
          onIncrement = { onStepHours(1) },
          testTagPrefix = "hours_per_week",
          modifier = Modifier.weight(1f),
        )
        AssumptionStepperBox(
          label = stringResource(R.string.salary_weeks_per_year),
          valueText = state.weeksPerYearText,
          onValueChange = onWeeksChange,
          onDecrement = { onStepWeeks(-1) },
          onIncrement = { onStepWeeks(1) },
          testTagPrefix = "weeks_per_year",
          modifier = Modifier.weight(1f),
        )
      }

      // Estimated Tax Rate Section (Preset chips + Direct Editable %)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.salary_estimated_tax_rate),
            style = MaterialTheme.typography.titleSmall,
            color = palette.inkPrimary,
          )

          // Editable tax rate pill
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = palette.mintBadgeBg,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              BasicTextField(
                value = state.taxRateText,
                onValueChange = onTaxRateChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.labelLarge.copy(
                  color = palette.mintBadgeFg,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                  textAlign = TextAlign.End,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(palette.mintBadgeFg),
                modifier = Modifier
                  .widthIn(min = 24.dp, max = 56.dp)
                  .testTag("tax_rate_input"),
              )
              Text(
                text = "%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.mintBadgeFg,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val presets = listOf(
            BigDecimal("15"),
            BigDecimal("22.5"),
            BigDecimal("28"),
            BigDecimal("35"),
          )
          presets.forEach { preset ->
            val isSelected = state.input.taxRatePercent.compareTo(preset) == 0
            TaxPresetChip(
              label = SalaryEngine.formatPercent(preset),
              selected = isSelected,
              testTag = "tax_preset_${preset.toPlainString()}",
              onClick = { onTaxRateSelected(preset) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PayPeriodPill(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  val bg by animateColorAsState(
    targetValue = if (selected) palette.coral else Color.Transparent,
    label = "period_pill_bg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) Color.White else palette.inkSecondary,
    label = "period_pill_fg",
  )

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(999.dp))
      .background(bg)
      .clickable(role = Role.Tab, onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      ),
      color = fg,
      maxLines = 1,
    )
  }
}

@Composable
private fun AssumptionStepperBox(
  label: String,
  valueText: String,
  onValueChange: (String) -> Unit,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = palette.innerSurface,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = palette.inkSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onDecrement)
            .testTag("${testTagPrefix}_dec"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(palette.cardSurface),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Remove,
              contentDescription = stringResource(R.string.cd_decrease),
              tint = palette.inkPrimary,
              modifier = Modifier.size(16.dp),
            )
          }
        }

        BasicTextField(
          value = valueText,
          onValueChange = onValueChange,
          singleLine = true,
          textStyle = TabularValueStyle.copy(
            color = palette.inkPrimary,
            textAlign = TextAlign.Center,
          ),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          cursorBrush = SolidColor(palette.coral),
          modifier = Modifier
            .widthIn(min = 32.dp, max = 56.dp)
            .testTag("${testTagPrefix}_input"),
        )

        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onIncrement)
            .testTag("${testTagPrefix}_inc"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(palette.coralSoft),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.cd_increase),
              tint = palette.coralDeep,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TaxPresetChip(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  val bg by animateColorAsState(
    targetValue = if (selected) palette.emeraldSelectedBg else palette.trackSurface,
    label = "tax_chip_bg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) palette.emeraldSelectedFg else palette.inkPrimary,
    label = "tax_chip_fg",
  )

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(999.dp))
      .background(bg)
      .clickable(role = Role.Button, onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(
        fontFeatureSettings = "tnum",
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
      ),
      color = fg,
      maxLines = 1,
    )
  }
}

@Composable
private fun NetTakeHomeHeroCard(
  state: SalaryUiState,
) {
  val palette = LocalPastelPalette.current
  val breakdown = state.breakdown
  val currency = state.currency

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = Color.Transparent,
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(palette.peachHeroStart, palette.peachHeroEnd),
          )
        )
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top header row + Mint Green Kept Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = palette.coralDeep,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.salary_net_take_home),
            style = MaterialTheme.typography.labelSmall,
            color = palette.coralDeep,
          )
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = palette.mintBadgeBg,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
              contentDescription = null,
              tint = palette.mintBadgeFg,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "${SalaryEngine.formatPercent(breakdown.keptPercent).removeSuffix("%")}${stringResource(R.string.salary_kept_suffix)}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
              color = palette.mintBadgeFg,
            )
          }
        }
      }

      // Hero Take-Home Number
      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = SalaryEngine.formatCurrency(breakdown.annual.net, currency),
          style = TabularHeroMedium.copy(fontSize = 34.sp),
          color = palette.inkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("salary_hero_take_home"),
        )
        Text(
          text = "/ yr (est.)",
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = palette.inkSecondary,
          modifier = Modifier.padding(bottom = 5.dp),
        )
      }

      Text(
        text = stringResource(
          R.string.salary_est_monthly_equivalent,
          SalaryEngine.formatCurrency(breakdown.monthly.net, currency),
        ),
        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
        color = palette.inkSecondary,
      )

      // 3 Sub-Pills: Est. Gross, Est. Tax, Tax Rate
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HeroSummaryPill(
          label = stringResource(R.string.salary_est_gross_pay),
          value = SalaryEngine.formatCurrency(breakdown.annual.gross, currency, alwaysShowDecimals = false),
          valueColor = palette.inkPrimary,
          modifier = Modifier.weight(1f),
        )
        HeroSummaryPill(
          label = stringResource(R.string.salary_est_tax),
          value = "-${SalaryEngine.formatCurrency(breakdown.annual.tax, currency, alwaysShowDecimals = false)}",
          valueColor = palette.taxNegativeFg,
          modifier = Modifier.weight(1f),
        )
        HeroSummaryPill(
          label = stringResource(R.string.salary_tax_rate_label),
          value = SalaryEngine.formatPercent(breakdown.taxRatePercent),
          valueColor = palette.inkPrimary,
          modifier = Modifier.weight(0.85f),
        )
      }

      // Visible assumptions summary
      Text(
        text = "Assumes ${state.input.hoursPerWeek.stripTrailingZeros().toPlainString()} hrs/wk × ${state.input.weeksPerYear.stripTrailingZeros().toPlainString()} wks/yr (${SalaryEngine.formatInteger(breakdown.annualHours)} hrs) · ${SalaryEngine.formatPercent(breakdown.taxRatePercent)} est. tax",
        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
        color = palette.inkSecondary,
      )
    }
  }
}

@Composable
private fun HeroSummaryPill(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = palette.cardSurface.copy(alpha = 0.78f),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = palette.inkSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          fontFeatureSettings = "tnum",
        ),
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun PeriodBreakdownRow(
  title: String,
  figures: PeriodFigures,
  currency: CurrencyOption,
  icon: ImageVector,
  iconBg: Color,
  iconFg: Color,
  testTag: String,
) {
  val palette = LocalPastelPalette.current
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = palette.cardSurface,
    shadowElevation = 1.dp,
    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(iconBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconFg,
          modifier = Modifier.size(20.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.inkPrimary,
        )
        Text(
          text = "Gross ${SalaryEngine.formatCurrency(figures.gross, currency)} · Tax -${SalaryEngine.formatCurrency(figures.tax, currency)}",
          style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
          color = palette.inkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = SalaryEngine.formatCurrency(figures.net, currency),
          style = TabularValueStyle,
          color = palette.inkPrimary,
          maxLines = 1,
        )
        Text(
          text = stringResource(R.string.salary_net_pocket),
          style = MaterialTheme.typography.labelSmall,
          color = palette.netPositiveFg,
        )
      }
    }
  }
}
