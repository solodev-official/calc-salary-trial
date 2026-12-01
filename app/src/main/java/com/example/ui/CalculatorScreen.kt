package com.example.ui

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.CalcError
import com.example.engine.CalcOperator
import com.example.engine.CalculatorState
import com.example.ui.theme.LocalPastelPalette
import com.example.ui.theme.TabularDisplayLarge

@Composable
fun CalculatorScreen(
  state: CalculatorState,
  onDigit: (Char) -> Unit,
  onDecimal: () -> Unit,
  onOperator: (CalcOperator) -> Unit,
  onOpenParen: () -> Unit,
  onCloseParen: () -> Unit,
  onPercent: () -> Unit,
  onToggleSign: () -> Unit,
  onBackspace: () -> Unit,
  onClearAll: () -> Unit,
  onEquals: () -> Unit,
  onCopyResult: () -> Unit,
  onUseInSalary: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalPastelPalette.current
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Display Card
      CalculatorDisplayCard(
        state = state,
        onOpenParen = onOpenParen,
        onCloseParen = onCloseParen,
        onCopyResult = onCopyResult,
      )

      // 4x5 Pastel Keypad
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        // Row 1: AC, +/-, %, ÷
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KeypadButton(
            label = "AC",
            bgColor = palette.keyAcBg,
            fgColor = palette.keyAcFg,
            testTag = "key_ac",
            onClick = onClearAll,
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "+/-",
            bgColor = palette.keyUtilityBg,
            fgColor = palette.keyUtilityFg,
            testTag = "key_sign",
            onClick = onToggleSign,
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "%",
            bgColor = palette.keyPercentBg,
            fgColor = palette.keyPercentFg,
            testTag = "key_percent",
            onClick = onPercent,
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "÷",
            bgColor = palette.keyDivideBg,
            fgColor = palette.keyDivideFg,
            testTag = "key_divide",
            onClick = { onOperator(CalcOperator.DIVIDE) },
            modifier = Modifier.weight(1f),
          )
        }

        // Row 2: 7, 8, 9, ×
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KeypadButton(
            label = "7",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_7",
            onClick = { onDigit('7') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "8",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_8",
            onClick = { onDigit('8') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "9",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_9",
            onClick = { onDigit('9') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "×",
            bgColor = palette.keyMultiplyBg,
            fgColor = palette.keyMultiplyFg,
            testTag = "key_multiply",
            onClick = { onOperator(CalcOperator.MULTIPLY) },
            modifier = Modifier.weight(1f),
          )
        }

        // Row 3: 4, 5, 6, −
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KeypadButton(
            label = "4",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_4",
            onClick = { onDigit('4') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "5",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_5",
            onClick = { onDigit('5') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "6",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_6",
            onClick = { onDigit('6') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "−",
            bgColor = palette.keyMinusBg,
            fgColor = palette.keyMinusFg,
            testTag = "key_minus",
            onClick = { onOperator(CalcOperator.SUBTRACT) },
            modifier = Modifier.weight(1f),
          )
        }

        // Row 4: 1, 2, 3, +
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KeypadButton(
            label = "1",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_1",
            onClick = { onDigit('1') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "2",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_2",
            onClick = { onDigit('2') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "3",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_3",
            onClick = { onDigit('3') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "+",
            bgColor = palette.keyPlusBg,
            fgColor = palette.keyPlusFg,
            testTag = "key_plus",
            onClick = { onOperator(CalcOperator.ADD) },
            modifier = Modifier.weight(1f),
          )
        }

        // Row 5: 0, ., ⌫, =
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KeypadButton(
            label = "0",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_0",
            onClick = { onDigit('0') },
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = ".",
            bgColor = palette.keyDigitBg,
            fgColor = palette.keyDigitFg,
            testTag = "key_decimal",
            onClick = onDecimal,
            modifier = Modifier.weight(1f),
          )
          KeypadIconButton(
            icon = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = stringResource(R.string.cd_backspace),
            bgColor = palette.keyUtilityBg,
            fgColor = palette.keyUtilityFg,
            testTag = "key_backspace",
            onClick = onBackspace,
            modifier = Modifier.weight(1f),
          )
          KeypadButton(
            label = "=",
            bgColor = palette.keyEqualsBg,
            fgColor = palette.keyEqualsFg,
            testTag = "key_equals",
            onClick = onEquals,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Use in Salary Mode Banner
      UseInSalaryBanner(onUseInSalary = onUseInSalary)
    }
  }
}

@Composable
private fun CalculatorDisplayCard(
  state: CalculatorState,
  onOpenParen: () -> Unit,
  onCloseParen: () -> Unit,
  onCopyResult: () -> Unit,
) {
  val palette = LocalPastelPalette.current
  val mintGlow = palette.mintBadgeBg.copy(alpha = 0.28f)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = palette.cardSurface,
    shadowElevation = 2.dp,
    border = BorderStroke(1.dp, palette.border.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(mintGlow, Color.Transparent),
              center = Offset(size.width * 0.14f, size.height * 0.88f),
              radius = size.width * 0.45f,
            ),
            radius = size.width * 0.45f,
            center = Offset(size.width * 0.14f, size.height * 0.88f),
          )
        }
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top indicator row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = palette.trackSurface,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(palette.netPositiveFg),
            )
            Text(
              text = stringResource(R.string.badge_standard_calc),
              style = MaterialTheme.typography.labelSmall,
              color = palette.inkSecondary,
            )
          }
        }

        if (state.livePreview != null && state.error == null) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = palette.mintBannerStart,
          ) {
            Text(
              text = "= ${state.livePreview}",
              style = MaterialTheme.typography.labelMedium,
              color = palette.mintBadgeFg,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Expression line (smaller line above result)
      val exprScroll = rememberScrollState()
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(22.dp),
        contentAlignment = Alignment.CenterEnd,
      ) {
        Text(
          text = state.expressionLine.ifEmpty { " " },
          style = MaterialTheme.typography.bodyMedium.copy(
            fontFeatureSettings = "tnum",
          ),
          color = palette.inkSecondary,
          maxLines = 1,
          textAlign = TextAlign.End,
          modifier = Modifier
            .horizontalScroll(exprScroll)
            .testTag("calc_expression_line"),
        )
      }

      // Large right-aligned display or error message
      val errorText = when (state.error) {
        CalcError.DivisionByZero -> stringResource(R.string.error_divide_by_zero)
        CalcError.InvalidExpression -> stringResource(R.string.error_invalid_expression)
        CalcError.Overflow -> stringResource(R.string.error_invalid_expression)
        null -> null
      }

      val displayText = errorText ?: state.displayLine
      val dynamicFontSize = when {
        errorText != null -> 24.sp
        displayText.length > 14 -> 28.sp
        displayText.length > 10 -> 34.sp
        else -> 44.sp
      }

      val displayScroll = rememberScrollState()
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp),
        contentAlignment = Alignment.CenterEnd,
      ) {
        Text(
          text = displayText,
          style = TabularDisplayLarge.copy(fontSize = dynamicFontSize),
          color = if (errorText != null) palette.keyAcFg else palette.inkPrimary,
          maxLines = 1,
          textAlign = TextAlign.End,
          modifier = Modifier
            .horizontalScroll(displayScroll)
            .testTag("calc_result_display"),
        )
      }

      // Utility pill row: (, ), Copy
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SmallPillAction(
          label = "(",
          bgColor = palette.trackSurface,
          fgColor = palette.inkPrimary,
          testTag = "key_open_paren",
          onClick = onOpenParen,
        )
        SmallPillAction(
          label = ")",
          bgColor = palette.trackSurface,
          fgColor = palette.inkPrimary,
          testTag = "key_close_paren",
          onClick = onCloseParen,
        )
        Spacer(modifier = Modifier.weight(1f))
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = palette.keyPercentBg,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClick = onCopyResult)
            .testTag("btn_copy_result"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = stringResource(R.string.cd_copy),
              tint = palette.keyPercentFg,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.action_copy),
              style = MaterialTheme.typography.labelLarge,
              color = palette.keyPercentFg,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SmallPillAction(
  label: String,
  bgColor: Color,
  fgColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = bgColor,
    modifier = Modifier
      .heightIn(min = 48.dp)
      .widthIn(min = 52.dp)
      .clip(RoundedCornerShape(999.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .testTag(testTag),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = fgColor,
      )
    }
  }
}

@Composable
private fun KeypadButton(
  label: String,
  bgColor: Color,
  fgColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(62.dp)
      .clip(RoundedCornerShape(31.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(31.dp),
    color = bgColor,
    shadowElevation = if (bgColor == Color.White) 1.dp else 0.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.headlineSmall.copy(
          fontSize = 22.sp,
          fontWeight = FontWeight.SemiBold,
          fontFeatureSettings = "tnum",
        ),
        color = fgColor,
      )
    }
  }
}

@Composable
private fun KeypadIconButton(
  icon: ImageVector,
  contentDescription: String,
  bgColor: Color,
  fgColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(62.dp)
      .clip(RoundedCornerShape(31.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(31.dp),
    color = bgColor,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = fgColor,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun UseInSalaryBanner(
  onUseInSalary: () -> Unit,
) {
  val palette = LocalPastelPalette.current
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = Color.Transparent,
    border = BorderStroke(1.dp, palette.mintBadgeBg.copy(alpha = 0.6f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.horizontalGradient(
            colors = listOf(palette.mintBannerStart, palette.cardSurface),
          )
        )
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(palette.mintBadgeBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = palette.mintBadgeFg,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.use_in_salary_title),
          style = MaterialTheme.typography.titleSmall,
          color = palette.inkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stringResource(R.string.use_in_salary_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = palette.inkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Button(
        onClick = onUseInSalary,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = palette.coral,
          contentColor = Color.White,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("btn_use_in_salary"),
      ) {
        Text(
          text = stringResource(R.string.action_model),
          style = MaterialTheme.typography.labelLarge,
        )
        Spacer(modifier = Modifier.size(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}
