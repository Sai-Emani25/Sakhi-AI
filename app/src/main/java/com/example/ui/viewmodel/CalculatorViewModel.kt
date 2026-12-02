package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.security.VaultSecurityManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.DecimalFormat
import kotlin.random.Random

data class MathQuestion(
    val prompt: String,
    val correctAnswer: Int,
    val options: List<Int>,
    val hint: String
)

data class CalculatorUiState(
    val expression: String = "",
    val displayValue: String = "0",
    val activeTabIsQuiz: Boolean = false,
    val quizScore: Int = 0,
    val currentQuestion: MathQuestion = generateQuestion(),
    val selectedQuizAnswer: Int? = null,
    val isAnswerCorrect: Boolean? = null,
    val studyReminderEnabled: Boolean = false
)

class CalculatorViewModel(
    private val securityManager: VaultSecurityManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CalculatorUiState(
            quizScore = securityManager.getMathQuizScore(),
            studyReminderEnabled = securityManager.isStudyReminderEnabled()
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val formatter = DecimalFormat("#.######")
    private var justEvaluated = false

    fun refreshFromVaultPrefs() {
        _uiState.update {
            it.copy(
                studyReminderEnabled = securityManager.isStudyReminderEnabled(),
                quizScore = securityManager.getMathQuizScore()
            )
        }
    }

    fun selectTab(isQuiz: Boolean) {
        _uiState.update { it.copy(activeTabIsQuiz = isQuiz) }
    }

    fun onDigitPressed(digit: String) {
        _uiState.update { state ->
            val current = if (justEvaluated || state.displayValue == "0" || state.displayValue == "Error") {
                justEvaluated = false
                if (digit == ".") "0." else digit
            } else {
                if (digit == "." && currentLastNumberHasDot(state.displayValue)) {
                    state.displayValue
                } else {
                    state.displayValue + digit
                }
            }
            state.copy(displayValue = current)
        }
    }

    fun onOperatorPressed(op: String) {
        justEvaluated = false
        _uiState.update { state ->
            val cleanDisplay = if (state.displayValue == "Error") "0" else state.displayValue
            val updated = if (cleanDisplay.lastOrNull() in setOf('+', '-', '×', '÷')) {
                cleanDisplay.dropLast(1) + op
            } else {
                cleanDisplay + op
            }
            state.copy(displayValue = updated)
        }
    }

    fun onClearPressed() {
        justEvaluated = false
        _uiState.update {
            it.copy(expression = "", displayValue = "0")
        }
    }

    fun onBackspacePressed() {
        justEvaluated = false
        _uiState.update { state ->
            val next = if (state.displayValue.length <= 1 || state.displayValue == "Error") {
                "0"
            } else {
                state.displayValue.dropLast(1)
            }
            state.copy(displayValue = next)
        }
    }

    fun onPercentPressed() {
        _uiState.update { state ->
            val number = state.displayValue.toDoubleOrNull()
            if (number != null) {
                justEvaluated = true
                state.copy(
                    expression = "${state.displayValue}%",
                    displayValue = formatter.format(number / 100.0)
                )
            } else {
                state
            }
        }
    }

    /**
     * Returns true only when the current display input is an exact 4-to-8-digit PIN
     * (default '2015', or user-updated PIN) with no arithmetic operators.
     */
    fun shouldUnlockSakhi(input: String): Boolean {
        val trimmed = input.trim()
        return trimmed.length in 4..8 &&
            trimmed.all { it.isDigit() } &&
            securityManager.verifyPin(trimmed)
    }

    fun evaluateCurrentExpression() {
        val currentInput = _uiState.value.displayValue.trim()
        val result = evaluateArithmeticExpression(currentInput)
        justEvaluated = true
        _uiState.update {
            it.copy(
                expression = "$currentInput =",
                displayValue = result ?: "Error"
            )
        }
    }

    fun onQuizOptionSelected(option: Int) {
        val state = _uiState.value
        if (state.selectedQuizAnswer != null) return
        val correct = option == state.currentQuestion.correctAnswer
        if (correct) {
            securityManager.incrementMathQuizScore()
        }
        _uiState.update {
            it.copy(
                selectedQuizAnswer = option,
                isAnswerCorrect = correct,
                quizScore = if (correct) it.quizScore + 1 else it.quizScore
            )
        }
    }

    fun onNextQuestion() {
        _uiState.update {
            it.copy(
                currentQuestion = generateQuestion(),
                selectedQuizAnswer = null,
                isAnswerCorrect = null
            )
        }
    }

    private fun currentLastNumberHasDot(expr: String): Boolean {
        val lastToken = expr.split('+', '-', '×', '÷').lastOrNull().orEmpty()
        return '.' in lastToken
    }

    private fun evaluateArithmeticExpression(raw: String): String? {
        return try {
            val cleaned = raw.replace('×', '*').replace('÷', '/')
            if (cleaned.isBlank()) return "0"
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return null
            val result = evaluateTokens(tokens) ?: return null
            if (result.isNaN() || result.isInfinite()) return null
            formatter.format(result)
        } catch (_: Exception) {
            null
        }
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        val numBuffer = StringBuilder()
        for (i in expr.indices) {
            val ch = expr[i]
            val isUnaryMinus = ch == '-' && (i == 0 || expr[i - 1] in setOf('+', '-', '*', '/'))
            if (ch.isDigit() || ch == '.' || isUnaryMinus) {
                numBuffer.append(ch)
            } else if (ch in setOf('+', '-', '*', '/')) {
                if (numBuffer.isNotEmpty()) {
                    tokens.add(numBuffer.toString())
                    numBuffer.clear()
                }
                tokens.add(ch.toString())
            }
        }
        if (numBuffer.isNotEmpty()) {
            tokens.add(numBuffer.toString())
        }
        return tokens
    }

    private fun evaluateTokens(tokens: List<String>): Double? {
        val values = mutableListOf<Double>()
        val ops = mutableListOf<String>()

        var i = 0
        val first = tokens.getOrNull(i)?.toDoubleOrNull() ?: return null
        values.add(first)
        i++

        while (i + 1 < tokens.size) {
            val op = tokens[i]
            val nextVal = tokens[i + 1].toDoubleOrNull() ?: return null
            if (op == "*" || op == "/") {
                val prev = values.removeAt(values.lastIndex)
                val computed = if (op == "*") prev * nextVal else {
                    if (nextVal == 0.0) return null else prev / nextVal
                }
                values.add(computed)
            } else {
                ops.add(op)
                values.add(nextVal)
            }
            i += 2
        }

        var total = values.firstOrNull() ?: return null
        for (idx in ops.indices) {
            val rhs = values[idx + 1]
            total = if (ops[idx] == "+") total + rhs else total - rhs
        }
        return total
    }

    class Factory(private val securityManager: VaultSecurityManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(securityManager) as T
        }
    }
}

private fun generateQuestion(): MathQuestion {
    val type = Random.nextInt(3)
    return when (type) {
        0 -> {
            val a = Random.nextInt(12, 48)
            val b = Random.nextInt(11, 39)
            val ans = a + b
            MathQuestion(
                prompt = "$a + $b = ?",
                correctAnswer = ans,
                options = buildOptions(ans),
                hint = "Add the ones digits first, then the tens."
            )
        }
        1 -> {
            val a = Random.nextInt(35, 95)
            val b = Random.nextInt(12, a - 5)
            val ans = a - b
            MathQuestion(
                prompt = "$a - $b = ?",
                correctAnswer = ans,
                options = buildOptions(ans),
                hint = "Count up from $b to $a in steps of 10."
            )
        }
        else -> {
            val a = Random.nextInt(4, 14)
            val b = Random.nextInt(3, 12)
            val ans = a * b
            MathQuestion(
                prompt = "$a × $b = ?",
                correctAnswer = ans,
                options = buildOptions(ans),
                hint = "Think of $a groups of $b."
            )
        }
    }
}

private fun buildOptions(answer: Int): List<Int> {
    val set = linkedSetOf(answer)
    val offsets = listOf(-4, -2, 2, 3, 5, -5, 10, -10)
    for (offset in offsets.shuffled()) {
        if (set.size >= 4) break
        val candidate = answer + offset
        if (candidate > 0) set.add(candidate)
    }
    return set.toList().shuffled()
}
