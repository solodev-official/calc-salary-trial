package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class PayPeriod {
  YEARLY,
  MONTHLY,
  HOURLY,
}

enum class CurrencyOption(
  val code: String,
  val symbol: String,
  val fractionDigits: Int,
) {
  USD("USD", "$", 2),
  EUR("EUR", "€", 2),
  GBP("GBP", "£", 2),
  CAD("CAD", "C$", 2),
  AUD("AUD", "A$", 2),
  CHF("CHF", "CHF ", 2),
  JPY("JPY", "¥", 0),
  INR("INR", "₹", 2),
}

data class SalaryInput(
  val amount: BigDecimal = BigDecimal("85000"),
  val period: PayPeriod = PayPeriod.YEARLY,
  val hoursPerWeek: BigDecimal = BigDecimal("40"),
  val weeksPerYear: BigDecimal = BigDecimal("52"),
  val taxRatePercent: BigDecimal = BigDecimal("22.5"),
  val currency: CurrencyOption = CurrencyOption.USD,
)

data class PeriodFigures(
  val gross: BigDecimal,
  val tax: BigDecimal,
  val net: BigDecimal,
)

data class SalaryBreakdown(
  val annualHours: BigDecimal,
  val annual: PeriodFigures,
  val monthly: PeriodFigures,
  val weekly: PeriodFigures,
  val hourly: PeriodFigures,
  val taxRatePercent: BigDecimal,
  val keptPercent: BigDecimal,
  val isValid: Boolean,
  val validationMessage: String? = null,
)

/**
 * Pure-Kotlin salary estimation engine.
 * Performs all conversions and tax calculations internally in [BigDecimal] and rounds only when formatting for display.
 */
object SalaryEngine {

  private val MC = MathContext(16, RoundingMode.HALF_UP)
  private val TWELVE = BigDecimal("12")
  private val HUNDRED = BigDecimal("100")

  fun calculate(input: SalaryInput): SalaryBreakdown {
    val zeroFigures = PeriodFigures(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)

    if (input.amount < BigDecimal.ZERO) {
      return SalaryBreakdown(
        annualHours = BigDecimal.ZERO,
        annual = zeroFigures,
        monthly = zeroFigures,
        weekly = zeroFigures,
        hourly = zeroFigures,
        taxRatePercent = input.taxRatePercent,
        keptPercent = BigDecimal.ZERO,
        isValid = false,
        validationMessage = "Gross pay must be 0 or greater",
      )
    }

    if (input.hoursPerWeek <= BigDecimal.ZERO || input.hoursPerWeek > BigDecimal("168")) {
      return SalaryBreakdown(
        annualHours = BigDecimal.ZERO,
        annual = zeroFigures,
        monthly = zeroFigures,
        weekly = zeroFigures,
        hourly = zeroFigures,
        taxRatePercent = input.taxRatePercent,
        keptPercent = BigDecimal.ZERO,
        isValid = false,
        validationMessage = "Hours per week must be between 1 and 168",
      )
    }

    if (input.weeksPerYear <= BigDecimal.ZERO || input.weeksPerYear > BigDecimal("52.2")) {
      return SalaryBreakdown(
        annualHours = BigDecimal.ZERO,
        annual = zeroFigures,
        monthly = zeroFigures,
        weekly = zeroFigures,
        hourly = zeroFigures,
        taxRatePercent = input.taxRatePercent,
        keptPercent = BigDecimal.ZERO,
        isValid = false,
        validationMessage = "Weeks per year must be between 1 and 52",
      )
    }

    if (input.taxRatePercent < BigDecimal.ZERO || input.taxRatePercent > HUNDRED) {
      return SalaryBreakdown(
        annualHours = BigDecimal.ZERO,
        annual = zeroFigures,
        monthly = zeroFigures,
        weekly = zeroFigures,
        hourly = zeroFigures,
        taxRatePercent = input.taxRatePercent,
        keptPercent = BigDecimal.ZERO,
        isValid = false,
        validationMessage = "Estimated tax rate must be between 0% and 100%",
      )
    }

    val annualHours = input.hoursPerWeek.multiply(input.weeksPerYear, MC)

    val grossAnnual = when (input.period) {
      PayPeriod.YEARLY -> input.amount
      PayPeriod.MONTHLY -> input.amount.multiply(TWELVE, MC)
      PayPeriod.HOURLY -> input.amount.multiply(annualHours, MC)
    }

    val grossMonthly = grossAnnual.divide(TWELVE, MC)
    val grossWeekly = grossAnnual.divide(input.weeksPerYear, MC)
    val grossHourly = grossAnnual.divide(annualHours, MC)

    val taxFraction = input.taxRatePercent.divide(HUNDRED, MC)

    fun figuresFor(gross: BigDecimal): PeriodFigures {
      val tax = gross.multiply(taxFraction, MC)
      val net = gross.subtract(tax, MC)
      return PeriodFigures(gross = gross, tax = tax, net = net)
    }

    val keptPercent = HUNDRED.subtract(input.taxRatePercent, MC).max(BigDecimal.ZERO)

    return SalaryBreakdown(
      annualHours = annualHours,
      annual = figuresFor(grossAnnual),
      monthly = figuresFor(grossMonthly),
      weekly = figuresFor(grossWeekly),
      hourly = figuresFor(grossHourly),
      taxRatePercent = input.taxRatePercent,
      keptPercent = keptPercent,
      isValid = true,
      validationMessage = null,
    )
  }

  fun convertAmount(
    amount: BigDecimal,
    from: PayPeriod,
    to: PayPeriod,
    hoursPerWeek: BigDecimal,
    weeksPerYear: BigDecimal,
  ): BigDecimal {
    if (from == to) return amount
    if (hoursPerWeek <= BigDecimal.ZERO || weeksPerYear <= BigDecimal.ZERO) return amount
    val annualHours = hoursPerWeek.multiply(weeksPerYear, MC)
    val annual = when (from) {
      PayPeriod.YEARLY -> amount
      PayPeriod.MONTHLY -> amount.multiply(TWELVE, MC)
      PayPeriod.HOURLY -> amount.multiply(annualHours, MC)
    }
    return when (to) {
      PayPeriod.YEARLY -> annual
      PayPeriod.MONTHLY -> annual.divide(TWELVE, MC)
      PayPeriod.HOURLY -> annual.divide(annualHours, MC)
    }
  }

  fun formatCurrency(
    value: BigDecimal,
    currency: CurrencyOption,
    alwaysShowDecimals: Boolean = true,
  ): String {
    val scale = currency.fractionDigits
    val rounded = value.setScale(scale, RoundingMode.HALF_UP)
    val pattern = if (scale == 0) {
      "#,##0"
    } else if (alwaysShowDecimals) {
      "#,##0.${"0".repeat(scale)}"
    } else {
      "#,##0.${"#".repeat(scale)}"
    }
    val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
    return if (rounded < BigDecimal.ZERO) {
      "-${currency.symbol}${df.format(rounded.abs())}"
    } else {
      "${currency.symbol}${df.format(rounded)}"
    }
  }

  fun formatEditableInput(value: BigDecimal, period: PayPeriod, currency: CurrencyOption): String {
    val scale = when {
      currency.fractionDigits == 0 && period != PayPeriod.HOURLY -> 0
      period == PayPeriod.HOURLY -> 2
      else -> 2
    }
    val rounded = value.setScale(scale, RoundingMode.HALF_UP).stripTrailingZeros()
    return if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
  }

  fun formatPercent(value: BigDecimal): String {
    val rounded = value.setScale(1, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = rounded.toPlainString()
    return "$plain%"
  }

  fun formatInteger(value: BigDecimal): String {
    val df = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    return df.format(value.setScale(0, RoundingMode.HALF_UP))
  }
}
