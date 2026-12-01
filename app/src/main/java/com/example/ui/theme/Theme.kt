package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PastelPalette(
  val background: Color = WarmBackground,
  val cardSurface: Color = WarmSurface,
  val innerSurface: Color = WarmSurfaceVariant,
  val trackSurface: Color = WarmTrack,
  val border: Color = WarmBorder,
  val inkPrimary: Color = InkPrimary,
  val inkSecondary: Color = InkSecondary,
  val inkMuted: Color = InkMuted,
  val coral: Color = CoralPrimary,
  val coralSoft: Color = CoralSoft,
  val coralDeep: Color = CoralDeep,
  val keyAcBg: Color = KeyAcBg,
  val keyAcFg: Color = KeyAcFg,
  val keyUtilityBg: Color = KeyUtilityBg,
  val keyUtilityFg: Color = KeyUtilityFg,
  val keyPercentBg: Color = KeyPercentBg,
  val keyPercentFg: Color = KeyPercentFg,
  val keyDivideBg: Color = KeyDivideBg,
  val keyDivideFg: Color = KeyDivideFg,
  val keyMultiplyBg: Color = KeyMultiplyBg,
  val keyMultiplyFg: Color = KeyMultiplyFg,
  val keyMinusBg: Color = KeyMinusBg,
  val keyMinusFg: Color = KeyMinusFg,
  val keyPlusBg: Color = KeyPlusBg,
  val keyPlusFg: Color = KeyPlusFg,
  val keyEqualsBg: Color = KeyEqualsBg,
  val keyEqualsFg: Color = KeyEqualsFg,
  val keyDigitBg: Color = KeyDigitBg,
  val keyDigitFg: Color = KeyDigitFg,
  val peachHeroStart: Color = PeachHeroStart,
  val peachHeroEnd: Color = PeachHeroEnd,
  val mintBadgeBg: Color = MintBadgeBg,
  val mintBadgeFg: Color = MintBadgeFg,
  val mintBannerStart: Color = MintBannerStart,
  val mintBannerEnd: Color = MintBannerEnd,
  val emeraldSelectedBg: Color = EmeraldSelectedBg,
  val emeraldSelectedFg: Color = EmeraldSelectedFg,
  val taxNegativeFg: Color = TaxNegativeFg,
  val netPositiveFg: Color = NetPositiveFg,
  val periodAnnualBg: Color = PeriodAnnualBg,
  val periodAnnualFg: Color = PeriodAnnualFg,
  val periodMonthlyBg: Color = PeriodMonthlyBg,
  val periodMonthlyFg: Color = PeriodMonthlyFg,
  val periodWeeklyBg: Color = PeriodWeeklyBg,
  val periodWeeklyFg: Color = PeriodWeeklyFg,
  val periodHourlyBg: Color = PeriodHourlyBg,
  val periodHourlyFg: Color = PeriodHourlyFg,
)

val LocalPastelPalette = staticCompositionLocalOf { PastelPalette() }

private val PastelLightColorScheme = lightColorScheme(
  primary = CoralPrimary,
  onPrimary = Color.White,
  primaryContainer = CoralSoft,
  onPrimaryContainer = CoralDeep,
  secondary = KeyMultiplyBg,
  onSecondary = KeyMultiplyFg,
  secondaryContainer = MintBannerStart,
  onSecondaryContainer = MintBadgeFg,
  tertiary = KeyPercentBg,
  onTertiary = KeyPercentFg,
  background = WarmBackground,
  onBackground = InkPrimary,
  surface = WarmSurface,
  onSurface = InkPrimary,
  surfaceVariant = WarmSurfaceVariant,
  onSurfaceVariant = InkSecondary,
  outline = WarmBorder,
  error = KeyAcFg,
  onError = Color.White,
  errorContainer = KeyAcBg,
  onErrorContainer = KeyAcFg,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
)

@Composable
fun CalcSalaryTheme(
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalPastelPalette provides PastelPalette()) {
    MaterialTheme(
      colorScheme = PastelLightColorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
