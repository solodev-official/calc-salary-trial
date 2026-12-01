package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.engine.CalcOperator
import com.example.engine.CalculatorEngine
import com.example.engine.CalculatorState
import com.example.engine.CurrencyOption
import com.example.engine.PayPeriod
import com.example.engine.SalaryBreakdown
import com.example.engine.SalaryEngine
import com.example.engine.SalaryInput
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab {
  CALCULATOR,
  SALARY,
  INSIGHTS,
}

data class SalaryUiState(
  val amountText: String = "85000",
  val period: PayPeriod = PayPeriod.YEARLY,
  val hoursPerWeekText: String = "40",
  val weeksPerYearText: String = "52",
  val taxRateText: String = "22.5",
  val currency: CurrencyOption = CurrencyOption.USD,
  val input: SalaryInput = SalaryInput(),
  val breakdown: SalaryBreakdown = SalaryEngine.calculate(SalaryInput()),
)

data class AppUiState(
  val activeTab: AppTab = AppTab.CALCULATOR,
  val calculator: CalculatorState = CalculatorEngine.initialState(),
  val salary: SalaryUiState = SalaryUiState(),
)

class AppViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(AppUiState())
  val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  // --- Calculator actions ---

  fun onDigit(digit: Char) {
    _uiState.update { it.copy(calculator = CalculatorEngine.onDigit(it.calculator, digit)) }
  }

  fun onDecimal() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onDecimal(it.calculator)) }
  }

  fun onOperator(op: CalcOperator) {
    _uiState.update { it.copy(calculator = CalculatorEngine.onOperator(it.calculator, op)) }
  }

  fun onOpenParen() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onOpenParen(it.calculator)) }
  }

  fun onCloseParen() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onCloseParen(it.calculator)) }
  }

  fun onPercent() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onPercent(it.calculator)) }
  }

  fun onToggleSign() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onToggleSign(it.calculator)) }
  }

  fun onBackspace() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onBackspace(it.calculator)) }
  }

  fun onClearAll() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onClearAll()) }
  }

  fun onEquals() {
    _uiState.update { it.copy(calculator = CalculatorEngine.onEquals(it.calculator)) }
  }

  fun getClipboardText(): String {
    return CalculatorEngine.formatForClipboard(_uiState.value.calculator)
  }

  fun useCalculatorResultInSalary() {
    val calc = _uiState.value.calculator
    val numeric = calc.internalValue?.abs()
    if (numeric != null && numeric > BigDecimal.ZERO) {
      _uiState.update { state ->
        val currentSalary = state.salary
        val formatted = numeric.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        val updatedSalary = rebuildSalaryState(
          currentSalary.copy(
            amountText = formatted,
            input = currentSalary.input.copy(amount = numeric),
          )
        )
        state.copy(
          activeTab = AppTab.SALARY,
          salary = updatedSalary,
        )
      }
    } else {
      _uiState.update { it.copy(activeTab = AppTab.SALARY) }
    }
  }

  // --- Salary actions ---

  fun onSalaryAmountChange(raw: String) {
    val sanitized = sanitizeDecimalInput(raw, maxDecimals = 2) ?: return
    _uiState.update { state ->
      val parsed = sanitized.toBigDecimalOrNull() ?: BigDecimal.ZERO
      val updatedSalary = rebuildSalaryState(
        state.salary.copy(
          amountText = sanitized,
          input = state.salary.input.copy(amount = parsed),
        )
      )
      state.copy(salary = updatedSalary)
    }
  }

  fun onSalaryPeriodSelected(newPeriod: PayPeriod) {
    _uiState.update { state ->
      val sal = state.salary
      if (sal.period == newPeriod) return@update state
      val converted = SalaryEngine.convertAmount(
        amount = sal.input.amount,
        from = sal.period,
        to = newPeriod,
        hoursPerWeek = sal.input.hoursPerWeek,
        weeksPerYear = sal.input.weeksPerYear,
      )
      val formatted = SalaryEngine.formatEditableInput(converted, newPeriod, sal.currency)
      val updatedSalary = rebuildSalaryState(
        sal.copy(
          amountText = formatted,
          period = newPeriod,
          input = sal.input.copy(amount = converted, period = newPeriod),
        )
      )
      state.copy(salary = updatedSalary)
    }
  }

  fun onCurrencySelected(currency: CurrencyOption) {
    _uiState.update { state ->
      val updatedSalary = rebuildSalaryState(
        state.salary.copy(
          currency = currency,
          input = state.salary.input.copy(currency = currency),
        )
      )
      state.copy(salary = updatedSalary)
    }
  }

  fun stepHoursPerWeek(delta: Int) {
    val current = _uiState.value.salary.input.hoursPerWeek
    val next = (current + BigDecimal(delta)).coerceIn(BigDecimal.ONE, BigDecimal("168"))
    onHoursPerWeekChange(next.stripTrailingZeros().toPlainString())
  }

  fun onHoursPerWeekChange(raw: String) {
    val sanitized = sanitizeDecimalInput(raw, maxDecimals = 1) ?: return
    _uiState.update { state ->
      val parsed = sanitized.toBigDecimalOrNull() ?: BigDecimal.ZERO
      val updatedSalary = rebuildSalaryState(
        state.salary.copy(
          hoursPerWeekText = sanitized,
          input = state.salary.input.copy(hoursPerWeek = parsed),
        )
      )
      state.copy(salary = updatedSalary)
    }
  }

  fun stepWeeksPerYear(delta: Int) {
    val current = _uiState.value.salary.input.weeksPerYear
    val next = (current + BigDecimal(delta)).coerceIn(BigDecimal.ONE, BigDecimal("52"))
    onWeeksPerYearChange(next.stripTrailingZeros().toPlainString())
  }

  fun onWeeksPerYearChange(raw: String) {
    val sanitized = sanitizeDecimalInput(raw, maxDecimals = 1) ?: return
    _uiState.update { state ->
      val parsed = sanitized.toBigDecimalOrNull() ?: BigDecimal.ZERO
      val updatedSalary = rebuildSalaryState(
        state.salary.copy(
          weeksPerYearText = sanitized,
          input = state.salary.input.copy(weeksPerYear = parsed),
        )
      )
      state.copy(salary = updatedSalary)
    }
  }

  fun onTaxRateSelected(rate: BigDecimal) {
    onTaxRateChange(rate.stripTrailingZeros().toPlainString())
  }

  fun onTaxRateChange(raw: String) {
    val sanitized = sanitizeDecimalInput(raw, maxDecimals = 2) ?: return
    _uiState.update { state ->
      val parsed = sanitized.toBigDecimalOrNull() ?: BigDecimal.ZERO
      val updatedSalary = rebuildSalaryState(
        state.salary.copy(
          taxRateText = sanitized,
          input = state.salary.input.copy(taxRatePercent = parsed),
        )
      )
      state.copy(salary = updatedSalary)
    }
  }

  fun buildSalarySummaryForClipboard(): String {
    val sal = _uiState.value.salary
    val b = sal.breakdown
    val c = sal.currency
    return buildString {
      appendLine("Calc & Salary — Estimated Take-Home Summary")
      appendLine("Assumptions: ${sal.input.hoursPerWeek.stripTrailingZeros()} hrs/wk × ${sal.input.weeksPerYear.stripTrailingZeros()} wks/yr, ${SalaryEngine.formatPercent(b.taxRatePercent)} est. tax")
      appendLine("Annual (Est.): Gross ${SalaryEngine.formatCurrency(b.annual.gross, c)} | Tax -${SalaryEngine.formatCurrency(b.annual.tax, c)} | Net ${SalaryEngine.formatCurrency(b.annual.net, c)}")
      appendLine("Monthly (Est.): Gross ${SalaryEngine.formatCurrency(b.monthly.gross, c)} | Tax -${SalaryEngine.formatCurrency(b.monthly.tax, c)} | Net ${SalaryEngine.formatCurrency(b.monthly.net, c)}")
      appendLine("Weekly (Est.): Gross ${SalaryEngine.formatCurrency(b.weekly.gross, c)} | Tax -${SalaryEngine.formatCurrency(b.weekly.tax, c)} | Net ${SalaryEngine.formatCurrency(b.weekly.net, c)}")
      append("Hourly (Est.): Gross ${SalaryEngine.formatCurrency(b.hourly.gross, c)} | Tax -${SalaryEngine.formatCurrency(b.hourly.tax, c)} | Net ${SalaryEngine.formatCurrency(b.hourly.net, c)}")
    }
  }

  private fun rebuildSalaryState(sal: SalaryUiState): SalaryUiState {
    return sal.copy(breakdown = SalaryEngine.calculate(sal.input))
  }

  private fun sanitizeDecimalInput(raw: String, maxDecimals: Int): String? {
    if (raw.length > 14) return null
    var dotSeen = false
    var decimals = 0
    val sb = StringBuilder()
    for (ch in raw) {
      when {
        ch.isDigit() -> {
          if (dotSeen) {
            if (decimals >= maxDecimals) return null
            decimals++
          }
          sb.append(ch)
        }
        ch == '.' && !dotSeen -> {
          dotSeen = true
          if (sb.isEmpty()) sb.append('0')
          sb.append('.')
        }
        ch == ',' -> Unit // ignore commas if pasted
        else -> return null
      }
    }
    return sb.toString()
  }
}
