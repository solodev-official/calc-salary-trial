package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class CalcOperator(val symbol: String) {
  ADD("+"),
  SUBTRACT("−"),
  MULTIPLY("×"),
  DIVIDE("÷"),
}

sealed interface CalcError {
  data object DivisionByZero : CalcError
  data object InvalidExpression : CalcError
  data object Overflow : CalcError
}

sealed interface EvalResult {
  data class Success(val value: BigDecimal) : EvalResult
  data class Error(val error: CalcError) : EvalResult
}

data class CalculatorState(
  val rawTokens: List<CalcToken> = listOf(CalcToken.Number("0")),
  val expressionLine: String = "",
  val displayLine: String = "0",
  val livePreview: String? = null,
  val internalValue: BigDecimal? = BigDecimal.ZERO,
  val isResultShown: Boolean = false,
  val error: CalcError? = null,
)

sealed interface CalcToken {
  data class Number(val raw: String) : CalcToken
  data class Operator(val op: CalcOperator) : CalcToken
  data object OpenParen : CalcToken
  data object CloseParen : CalcToken
  data object Percent : CalcToken
}

/**
 * Pure-Kotlin expression evaluator and calculator state machine.
 * Keeps numeric values internally as high-precision [BigDecimal] instances and rounds only for display.
 */
object CalculatorEngine {

  private val MC = MathContext(16, RoundingMode.HALF_UP)
  private val HUNDRED = BigDecimal("100")
  private val MAX_ABS = BigDecimal("1E15")

  fun initialState(): CalculatorState = CalculatorState()

  fun onClearAll(): CalculatorState = CalculatorState()

  fun loadValue(value: BigDecimal): CalculatorState {
    val clean = normalizeScale(value)
    return CalculatorState(
      rawTokens = listOf(CalcToken.Number(clean.toPlainString())),
      expressionLine = "",
      displayLine = formatNumber(clean),
      livePreview = null,
      internalValue = clean,
      isResultShown = true,
      error = null,
    )
  }

  fun onDigit(state: CalculatorState, digit: Char): CalculatorState {
    require(digit in '0'..'9') { "Expected digit 0..9, got $digit" }
    val base = if (state.error != null || state.isResultShown) {
      CalculatorState(rawTokens = emptyList())
    } else {
      state
    }
    val tokens = base.rawTokens.toMutableList()
    val last = tokens.lastOrNull()
    when (last) {
      is CalcToken.Number -> {
        val nextRaw = when {
          last.raw == "0" -> digit.toString()
          last.raw == "-0" -> "-$digit"
          last.raw.length >= 16 -> last.raw
          else -> last.raw + digit
        }
        tokens[tokens.lastIndex] = CalcToken.Number(nextRaw)
      }
      is CalcToken.CloseParen, CalcToken.Percent -> {
        // Implicit multiplication when typing digit after ) or %
        tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
        tokens.add(CalcToken.Number(digit.toString()))
      }
      else -> {
        tokens.add(CalcToken.Number(digit.toString()))
      }
    }
    return deriveEditingState(tokens)
  }

  fun onDecimal(state: CalculatorState): CalculatorState {
    val base = if (state.error != null || state.isResultShown) {
      CalculatorState(rawTokens = emptyList())
    } else {
      state
    }
    val tokens = base.rawTokens.toMutableList()
    val last = tokens.lastOrNull()
    when (last) {
      is CalcToken.Number -> {
        if (!last.raw.contains('.')) {
          tokens[tokens.lastIndex] = CalcToken.Number("${last.raw}.")
        }
      }
      is CalcToken.CloseParen, CalcToken.Percent -> {
        tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
        tokens.add(CalcToken.Number("0."))
      }
      else -> {
        tokens.add(CalcToken.Number("0."))
      }
    }
    return deriveEditingState(tokens)
  }

  fun onOperator(state: CalculatorState, op: CalcOperator): CalculatorState {
    if (state.error != null) return state
    val tokens = if (state.isResultShown && state.internalValue != null) {
      mutableListOf(
        CalcToken.Number(normalizeScale(state.internalValue).toPlainString()),
        CalcToken.Operator(op),
      )
    } else {
      state.rawTokens.toMutableList()
    }

    if (tokens.isEmpty()) {
      tokens.add(CalcToken.Number("0"))
      tokens.add(CalcToken.Operator(op))
      return deriveEditingState(tokens)
    }

    if (!state.isResultShown) {
      when (val last = tokens.last()) {
        is CalcToken.Operator -> tokens[tokens.lastIndex] = CalcToken.Operator(op)
        is CalcToken.OpenParen -> {
          if (op == CalcOperator.SUBTRACT) {
            tokens.add(CalcToken.Number("-0"))
          }
        }
        else -> tokens.add(CalcToken.Operator(op))
      }
    }
    return deriveEditingState(tokens)
  }

  fun onOpenParen(state: CalculatorState): CalculatorState {
    val tokens = if (state.error != null || state.isResultShown) {
      mutableListOf<CalcToken>()
    } else {
      state.rawTokens.toMutableList()
    }
    val last = tokens.lastOrNull()
    if (last is CalcToken.Number) {
      if (tokens.size == 1 && last.raw == "0") {
        tokens.clear()
      } else {
        tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
      }
    } else if (last is CalcToken.CloseParen || last is CalcToken.Percent) {
      tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
    }
    tokens.add(CalcToken.OpenParen)
    return deriveEditingState(tokens)
  }

  fun onCloseParen(state: CalculatorState): CalculatorState {
    if (state.error != null || state.isResultShown) return state
    val tokens = state.rawTokens.toMutableList()
    val openCount = tokens.count { it is CalcToken.OpenParen }
    val closeCount = tokens.count { it is CalcToken.CloseParen }
    if (openCount <= closeCount) return state

    val last = tokens.lastOrNull()
    if (last is CalcToken.Number || last is CalcToken.CloseParen || last is CalcToken.Percent) {
      tokens.add(CalcToken.CloseParen)
      return deriveEditingState(tokens)
    }
    return state
  }

  fun onPercent(state: CalculatorState): CalculatorState {
    if (state.error != null) return state
    val tokens = if (state.isResultShown && state.internalValue != null) {
      mutableListOf<CalcToken>(CalcToken.Number(normalizeScale(state.internalValue).toPlainString()))
    } else {
      state.rawTokens.toMutableList()
    }
    val last = tokens.lastOrNull()
    if (last is CalcToken.Number || last is CalcToken.CloseParen) {
      tokens.add(CalcToken.Percent)
      return deriveEditingState(tokens)
    }
    return state
  }

  fun onToggleSign(state: CalculatorState): CalculatorState {
    if (state.error != null) return state
    if (state.isResultShown && state.internalValue != null) {
      val negated = state.internalValue.negate()
      return loadValue(negated)
    }
    val tokens = state.rawTokens.toMutableList()
    val last = tokens.lastOrNull()
    when (last) {
      is CalcToken.Number -> {
        val toggled = if (last.raw.startsWith("-")) {
          last.raw.removePrefix("-")
        } else {
          "-${last.raw}"
        }
        tokens[tokens.lastIndex] = CalcToken.Number(toggled)
        return deriveEditingState(tokens)
      }
      is CalcToken.CloseParen -> {
        // Wrap the matching parenthesized group or insert unary multiply by -1
        val matchingOpen = findMatchingOpenParen(tokens, tokens.lastIndex)
        if (matchingOpen >= 0) {
          if (matchingOpen > 0 && tokens[matchingOpen - 1] is CalcToken.Number &&
            (tokens[matchingOpen - 1] as CalcToken.Number).raw == "-1"
          ) {
            // Unwrap if already negated with -1 * (...)
          }
          tokens.add(matchingOpen, CalcToken.Operator(CalcOperator.MULTIPLY))
          tokens.add(matchingOpen, CalcToken.Number("-1"))
          return deriveEditingState(tokens)
        }
      }
      else -> {
        tokens.add(CalcToken.Number("-0"))
        return deriveEditingState(tokens)
      }
    }
    return state
  }

  fun onBackspace(state: CalculatorState): CalculatorState {
    if (state.error != null || state.isResultShown) {
      return CalculatorState()
    }
    val tokens = state.rawTokens.toMutableList()
    if (tokens.isEmpty()) return CalculatorState()
    when (val last = tokens.last()) {
      is CalcToken.Number -> {
        val shortened = last.raw.dropLast(1)
        if (shortened.isEmpty() || shortened == "-") {
          tokens.removeAt(tokens.lastIndex)
        } else {
          tokens[tokens.lastIndex] = CalcToken.Number(shortened)
        }
      }
      else -> tokens.removeAt(tokens.lastIndex)
    }
    if (tokens.isEmpty()) {
      tokens.add(CalcToken.Number("0"))
    }
    return deriveEditingState(tokens)
  }

  fun onEquals(state: CalculatorState): CalculatorState {
    if (state.error != null) return state
    if (state.isResultShown) return state
    val tokens = autoCloseParentheses(state.rawTokens)
    val expressionStr = formatTokens(tokens) + " ="
    return when (val result = evaluateTokens(tokens)) {
      is EvalResult.Success -> {
        val normalized = normalizeScale(result.value)
        CalculatorState(
          rawTokens = listOf(CalcToken.Number(normalized.toPlainString())),
          expressionLine = expressionStr,
          displayLine = formatNumber(normalized),
          livePreview = null,
          internalValue = normalized,
          isResultShown = true,
          error = null,
        )
      }
      is EvalResult.Error -> {
        state.copy(
          expressionLine = expressionStr,
          livePreview = null,
          isResultShown = false,
          error = result.error,
        )
      }
    }
  }

  /**
   * Pure expression evaluation from a raw string (useful for independent math validation).
   */
  fun evaluateExpression(expression: String): EvalResult {
    val tokens = tokenizeString(expression) ?: return EvalResult.Error(CalcError.InvalidExpression)
    if (tokens.isEmpty()) return EvalResult.Error(CalcError.InvalidExpression)
    return evaluateTokens(tokens)
  }

  fun formatNumber(value: BigDecimal): String {
    val normalized = normalizeScale(value)
    if (normalized.abs() >= MAX_ABS || (normalized.compareTo(BigDecimal.ZERO) != 0 && normalized.abs() < BigDecimal("1E-8"))) {
      val sci = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
      return sci.format(normalized)
    }
    val rounded = normalized.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
    val integerPart = rounded.toBigInteger()
    val intFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    val isNegativeZero = rounded < BigDecimal.ZERO && integerPart.signum() == 0
    val formattedInt = if (isNegativeZero) "-0" else intFormat.format(integerPart)
    val plain = rounded.toPlainString()
    val dotIndex = plain.indexOf('.')
    return if (dotIndex >= 0) {
      val fracPart = plain.substring(dotIndex)
      "$formattedInt$fracPart"
    } else {
      formattedInt
    }
  }

  fun formatForClipboard(state: CalculatorState): String {
    val value = state.internalValue ?: return state.displayLine
    return normalizeScale(value).toPlainString()
  }

  private fun deriveEditingState(tokens: List<CalcToken>): CalculatorState {
    val formattedExpr = formatTokens(tokens)
    val last = tokens.lastOrNull()
    val hasOperatorOrParen = tokens.any {
      it is CalcToken.Operator || it is CalcToken.OpenParen || it is CalcToken.CloseParen || it is CalcToken.Percent
    }

    val display = when (last) {
      is CalcToken.Number -> formatRawNumberToken(last.raw)
      is CalcToken.Percent, is CalcToken.CloseParen -> {
        when (val res = evaluateTokens(autoCloseParentheses(tokens))) {
          is EvalResult.Success -> formatNumber(res.value)
          is EvalResult.Error -> formattedExpr
        }
      }
      is CalcToken.Operator -> {
        val prefix = tokens.dropLast(1)
        when (val res = evaluateTokens(autoCloseParentheses(prefix))) {
          is EvalResult.Success -> formatNumber(res.value)
          is EvalResult.Error -> "0"
        }
      }
      is CalcToken.OpenParen -> "("
      null -> "0"
    }

    val evalForPreview = if (hasOperatorOrParen && last !is CalcToken.Operator && last !is CalcToken.OpenParen) {
      evaluateTokens(autoCloseParentheses(tokens))
    } else {
      null
    }

    val previewText = when (evalForPreview) {
      is EvalResult.Success -> formatNumber(evalForPreview.value)
      else -> null
    }

    val internal = when {
      evalForPreview is EvalResult.Success -> normalizeScale(evalForPreview.value)
      tokens.size == 1 && last is CalcToken.Number -> parseRawNumber(last.raw)
      last is CalcToken.Number -> parseRawNumber(last.raw)
      else -> null
    }

    return CalculatorState(
      rawTokens = tokens,
      expressionLine = if (hasOperatorOrParen) formattedExpr else "",
      displayLine = display,
      livePreview = if (previewText != null && previewText != display) previewText else null,
      internalValue = internal,
      isResultShown = false,
      error = null,
    )
  }

  private fun formatRawNumberToken(raw: String): String {
    if (raw == "-") return "-"
    if (raw == "-0") return "-0"
    val isNeg = raw.startsWith("-")
    val unsigned = if (isNeg) raw.drop(1) else raw
    val parts = unsigned.split('.', limit = 2)
    val intDigits = parts[0].ifEmpty { "0" }
    val intFormatted = try {
      val bd = BigDecimal(intDigits)
      DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).format(bd)
    } catch (_: Exception) {
      intDigits
    }
    val prefix = if (isNeg) "-" else ""
    return if (parts.size == 2) "$prefix$intFormatted.${parts[1]}" else "$prefix$intFormatted"
  }

  private fun parseRawNumber(raw: String): BigDecimal? {
    if (raw.isEmpty() || raw == "-" || raw == "." || raw == "-.") return null
    val sanitized = if (raw.endsWith(".")) raw.dropLast(1) else raw
    return sanitized.toBigDecimalOrNull()
  }

  private fun formatTokens(tokens: List<CalcToken>): String {
    val sb = StringBuilder()
    tokens.forEachIndexed { index, token ->
      when (token) {
        is CalcToken.Number -> {
          val formatted = formatRawNumberToken(token.raw)
          val prev = tokens.getOrNull(index - 1)
          if (token.raw.startsWith("-") && prev != null && prev !is CalcToken.OpenParen) {
            sb.append("($formatted)")
          } else {
            sb.append(formatted)
          }
        }
        is CalcToken.Operator -> sb.append(" ${token.op.symbol} ")
        is CalcToken.OpenParen -> sb.append("(")
        is CalcToken.CloseParen -> sb.append(")")
        is CalcToken.Percent -> sb.append("%")
      }
    }
    return sb.toString().trim()
  }

  private fun autoCloseParentheses(tokens: List<CalcToken>): List<CalcToken> {
    val openCount = tokens.count { it is CalcToken.OpenParen }
    val closeCount = tokens.count { it is CalcToken.CloseParen }
    if (openCount <= closeCount) return tokens
    val result = tokens.toMutableList()
    repeat(openCount - closeCount) {
      result.add(CalcToken.CloseParen)
    }
    return result
  }

  private fun findMatchingOpenParen(tokens: List<CalcToken>, closeIndex: Int): Int {
    var depth = 0
    for (i in closeIndex downTo 0) {
      when (tokens[i]) {
        is CalcToken.CloseParen -> depth++
        is CalcToken.OpenParen -> {
          depth--
          if (depth == 0) return i
        }
        else -> Unit
      }
    }
    return -1
  }

  private fun normalizeScale(value: BigDecimal): BigDecimal {
    if (value.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO
    return value.round(MC).stripTrailingZeros()
  }

  internal fun evaluateTokens(tokens: List<CalcToken>): EvalResult {
    if (tokens.isEmpty()) return EvalResult.Error(CalcError.InvalidExpression)
    val parser = TokenParser(tokens)
    return try {
      val result = parser.parseExpression()
      if (!parser.isAtEnd()) {
        EvalResult.Error(CalcError.InvalidExpression)
      } else if (result.abs() > BigDecimal("1E100")) {
        EvalResult.Error(CalcError.Overflow)
      } else {
        EvalResult.Success(result)
      }
    } catch (_: DivisionByZeroException) {
      EvalResult.Error(CalcError.DivisionByZero)
    } catch (_: ParseException) {
      EvalResult.Error(CalcError.InvalidExpression)
    } catch (_: ArithmeticException) {
      EvalResult.Error(CalcError.Overflow)
    }
  }

  private fun tokenizeString(input: String): List<CalcToken>? {
    val cleaned = input.replace(",", "").replace(" ", "")
    if (cleaned.isEmpty()) return emptyList()
    val tokens = mutableListOf<CalcToken>()
    var i = 0
    while (i < cleaned.length) {
      val ch = cleaned[i]
      when {
        ch.isDigit() || ch == '.' -> {
          val start = i
          var dotSeen = ch == '.'
          i++
          while (i < cleaned.length && (cleaned[i].isDigit() || (cleaned[i] == '.' && !dotSeen))) {
            if (cleaned[i] == '.') dotSeen = true
            i++
          }
          val numStr = cleaned.substring(start, i)
          if (numStr == ".") return null
          val last = tokens.lastOrNull()
          if (last is CalcToken.CloseParen || last is CalcToken.Percent) {
            tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
          }
          tokens.add(CalcToken.Number(if (numStr.startsWith(".")) "0$numStr" else numStr))
        }
        ch == '+' -> {
          tokens.add(CalcToken.Operator(CalcOperator.ADD))
          i++
        }
        ch == '-' || ch == '−' -> {
          val prev = tokens.lastOrNull()
          val isUnary = prev == null || prev is CalcToken.Operator || prev is CalcToken.OpenParen
          if (isUnary) {
            // Check if followed by number
            if (i + 1 < cleaned.length && (cleaned[i + 1].isDigit() || cleaned[i + 1] == '.')) {
              val start = i + 1
              var j = start
              var dotSeen = false
              while (j < cleaned.length && (cleaned[j].isDigit() || (cleaned[j] == '.' && !dotSeen))) {
                if (cleaned[j] == '.') dotSeen = true
                j++
              }
              val num = cleaned.substring(start, j)
              tokens.add(CalcToken.Number(if (num.startsWith(".")) "-0$num" else "-$num"))
              i = j
            } else {
              tokens.add(CalcToken.Number("-1"))
              tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
              i++
            }
          } else {
            tokens.add(CalcToken.Operator(CalcOperator.SUBTRACT))
            i++
          }
        }
        ch == '*' || ch == '×' -> {
          tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
          i++
        }
        ch == '/' || ch == '÷' -> {
          tokens.add(CalcToken.Operator(CalcOperator.DIVIDE))
          i++
        }
        ch == '%' -> {
          tokens.add(CalcToken.Percent)
          i++
        }
        ch == '(' -> {
          val prev = tokens.lastOrNull()
          if (prev is CalcToken.Number || prev is CalcToken.CloseParen || prev is CalcToken.Percent) {
            tokens.add(CalcToken.Operator(CalcOperator.MULTIPLY))
          }
          tokens.add(CalcToken.OpenParen)
          i++
        }
        ch == ')' -> {
          tokens.add(CalcToken.CloseParen)
          i++
        }
        else -> return null
      }
    }
    return tokens
  }

  private class DivisionByZeroException : RuntimeException()
  private class ParseException : RuntimeException()

  private class TokenParser(private val tokens: List<CalcToken>) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    fun parseExpression(): BigDecimal {
      var left = parseTerm()
      while (!isAtEnd()) {
        val token = tokens[pos]
        if (token is CalcToken.Operator && (token.op == CalcOperator.ADD || token.op == CalcOperator.SUBTRACT)) {
          pos++
          val right = parseTerm()
          left = if (token.op == CalcOperator.ADD) left.add(right, MC) else left.subtract(right, MC)
        } else {
          break
        }
      }
      return left
    }

    private fun parseTerm(): BigDecimal {
      var left = parsePostfix()
      while (!isAtEnd()) {
        val token = tokens[pos]
        if (token is CalcToken.Operator && (token.op == CalcOperator.MULTIPLY || token.op == CalcOperator.DIVIDE)) {
          pos++
          val right = parsePostfix()
          left = if (token.op == CalcOperator.MULTIPLY) {
            left.multiply(right, MC)
          } else {
            if (right.compareTo(BigDecimal.ZERO) == 0) {
              throw DivisionByZeroException()
            }
            left.divide(right, MC)
          }
        } else {
          break
        }
      }
      return left
    }

    private fun parsePostfix(): BigDecimal {
      var value = parsePrimary()
      while (!isAtEnd() && tokens[pos] is CalcToken.Percent) {
        pos++
        value = value.divide(HUNDRED, MC)
      }
      return value
    }

    private fun parsePrimary(): BigDecimal {
      if (isAtEnd()) throw ParseException()
      return when (val token = tokens[pos]) {
        is CalcToken.Number -> {
          pos++
          val sanitized = if (token.raw.endsWith(".")) token.raw.dropLast(1) else token.raw
          if (sanitized.isEmpty() || sanitized == "-") throw ParseException()
          sanitized.toBigDecimalOrNull() ?: throw ParseException()
        }
        is CalcToken.OpenParen -> {
          pos++
          val inner = parseExpression()
          if (isAtEnd() || tokens[pos] !is CalcToken.CloseParen) {
            throw ParseException()
          }
          pos++
          inner
        }
        else -> throw ParseException()
      }
    }
  }
}
