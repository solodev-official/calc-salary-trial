package com.example

import com.example.engine.CalcError
import com.example.engine.CalcOperator
import com.example.engine.CalculatorEngine
import com.example.engine.CurrencyOption
import com.example.engine.EvalResult
import com.example.engine.PayPeriod
import com.example.engine.SalaryEngine
import com.example.engine.SalaryInput
import java.math.BigDecimal
import java.math.RoundingMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculationEnginesTest {

  @Test
  fun calculator_operatorPrecedence_evaluatesCorrectly() {
    val result = CalculatorEngine.evaluateExpression("2 + 3 * 4 - 6 / 2")
    assertTrue(result is EvalResult.Success)
    assertEquals(0, BigDecimal("11").compareTo((result as EvalResult.Success).value))
  }

  @Test
  fun calculator_nestedParentheses_evaluatesCorrectly() {
    val result = CalculatorEngine.evaluateExpression("(2 + 3) * (4 + (6 / 2))")
    assertTrue(result is EvalResult.Success)
    assertEquals(0, BigDecimal("35").compareTo((result as EvalResult.Success).value))
  }

  @Test
  fun calculator_percentageAndDecimals_maintainPrecision() {
    val result = CalculatorEngine.evaluateExpression("8450 * 1.25")
    assertTrue(result is EvalResult.Success)
    assertEquals(0, BigDecimal("10562.5").compareTo((result as EvalResult.Success).value))

    val pctResult = CalculatorEngine.evaluateExpression("200 * 15%")
    assertTrue(pctResult is EvalResult.Success)
    assertEquals(0, BigDecimal("30").compareTo((pctResult as EvalResult.Success).value))

    val floatClassic = CalculatorEngine.evaluateExpression("0.1 + 0.2")
    assertTrue(floatClassic is EvalResult.Success)
    assertEquals(0, BigDecimal("0.3").compareTo((floatClassic as EvalResult.Success).value))
  }

  @Test
  fun calculator_divisionByZero_returnsGracefulError() {
    val result = CalculatorEngine.evaluateExpression("42 / (5 - 5)")
    assertEquals(EvalResult.Error(CalcError.DivisionByZero), result)
  }

  @Test
  fun calculator_invalidExpression_returnsGracefulError() {
    val result = CalculatorEngine.evaluateExpression("5 + * 2")
    assertEquals(EvalResult.Error(CalcError.InvalidExpression), result)
  }

  @Test
  fun calculator_sessionFlow_signToggleBackspaceClearAndInternalPrecision() {
    var s = CalculatorEngine.initialState()
    s = CalculatorEngine.onDigit(s, '1')
    s = CalculatorEngine.onOperator(s, CalcOperator.DIVIDE)
    s = CalculatorEngine.onDigit(s, '3')
    s = CalculatorEngine.onEquals(s)

    assertNull(s.error)
    // Display rounds to 8 decimals, internal keeps 16 significant digits
    assertEquals("0.33333333", s.displayLine)
    assertTrue((s.internalValue?.scale() ?: 0) > 8)

    // Chaining * 3 recovers 1 cleanly
    s = CalculatorEngine.onOperator(s, CalcOperator.MULTIPLY)
    s = CalculatorEngine.onDigit(s, '3')
    s = CalculatorEngine.onEquals(s)
    assertEquals("1", s.displayLine)

    // Sign toggle
    s = CalculatorEngine.onToggleSign(s)
    assertEquals("-1", s.displayLine)

    // Backspace during editing
    s = CalculatorEngine.onClearAll()
    s = CalculatorEngine.onDigit(s, '4')
    s = CalculatorEngine.onDigit(s, '5')
    s = CalculatorEngine.onBackspace(s)
    assertEquals("4", s.displayLine)
  }

  @Test
  fun salary_defaultInput_calculatesExactTakeHomeAndBreakdown() {
    val breakdown = SalaryEngine.calculate(SalaryInput())
    assertTrue(breakdown.isValid)
    assertEquals(0, BigDecimal("2080").compareTo(breakdown.annualHours))
    assertEquals(0, BigDecimal("85000").compareTo(breakdown.annual.gross))
    assertEquals(0, BigDecimal("19125").compareTo(breakdown.annual.tax))
    assertEquals(0, BigDecimal("65875").compareTo(breakdown.annual.net))
    assertEquals(0, BigDecimal("77.5").compareTo(breakdown.keptPercent))
    assertEquals("$65,875.00", SalaryEngine.formatCurrency(breakdown.annual.net, CurrencyOption.USD))
    assertEquals("$5,489.58", SalaryEngine.formatCurrency(breakdown.monthly.net, CurrencyOption.USD))
    assertEquals("$31.67", SalaryEngine.formatCurrency(breakdown.hourly.net, CurrencyOption.USD))
  }

  @Test
  fun salary_periodConversion_convertsYearlyMonthlyHourly() {
    val hours = BigDecimal("40")
    val weeks = BigDecimal("52")

    val hourlyFromYearly = SalaryEngine.convertAmount(
      amount = BigDecimal("104000"),
      from = PayPeriod.YEARLY,
      to = PayPeriod.HOURLY,
      hoursPerWeek = hours,
      weeksPerYear = weeks,
    )
    assertEquals(0, BigDecimal("50").compareTo(hourlyFromYearly))

    val monthlyFromHourly = SalaryEngine.convertAmount(
      amount = BigDecimal("50"),
      from = PayPeriod.HOURLY,
      to = PayPeriod.MONTHLY,
      hoursPerWeek = hours,
      weeksPerYear = weeks,
    )
    assertEquals("8666.67", monthlyFromHourly.setScale(2, RoundingMode.HALF_UP).toPlainString())
  }

  @Test
  fun salary_invalidInputs_returnInvalidBreakdownWithoutThrowing() {
    val zeroHours = SalaryEngine.calculate(SalaryInput(hoursPerWeek = BigDecimal.ZERO))
    assertFalse(zeroHours.isValid)

    val overTax = SalaryEngine.calculate(SalaryInput(taxRatePercent = BigDecimal("120")))
    assertFalse(overTax.isValid)
  }
}
