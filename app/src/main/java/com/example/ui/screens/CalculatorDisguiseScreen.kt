package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppExtendedColors
import com.example.ui.theme.MathBuddyAppTheme
import com.example.ui.viewmodel.CalculatorViewModel

@Composable
fun CalculatorDisguiseScreen(
    viewModel: CalculatorViewModel,
    onSecretUnlock: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshFromVaultPrefs()
    }

    MathBuddyAppTheme(inPrivateVault = false) {
        val ext = LocalAppExtendedColors.current
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    MathBuddyHeader(
                        activeTabIsQuiz = state.activeTabIsQuiz,
                        studyReminderEnabled = state.studyReminderEnabled,
                        onSelectTab = viewModel::selectTab
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AnimatedContent(
                        targetState = state.activeTabIsQuiz,
                        label = "mathbuddy_mode_switch"
                    ) { isQuiz ->
                        if (!isQuiz) {
                            CalculatorPadContent(
                                expression = state.expression,
                                displayValue = state.displayValue,
                                onDigit = viewModel::onDigitPressed,
                                onOperator = viewModel::onOperatorPressed,
                                onClear = viewModel::onClearPressed,
                                onBackspace = viewModel::onBackspacePressed,
                                onPercent = viewModel::onPercentPressed,
                                onEquals = {
                                    if (viewModel.shouldUnlockSakhi(state.displayValue)) {
                                        viewModel.onClearPressed()
                                        onSecretUnlock()
                                    } else {
                                        viewModel.evaluateCurrentExpression()
                                    }
                                },
                                keySurface = ext.mathKeySurface,
                                operatorSurface = ext.mathOperatorSurface,
                                accentColor = ext.mathAccent
                            )
                        } else {
                            MathQuizContent(
                                score = state.quizScore,
                                prompt = state.currentQuestion.prompt,
                                options = state.currentQuestion.options,
                                correctAnswer = state.currentQuestion.correctAnswer,
                                selectedAnswer = state.selectedQuizAnswer,
                                hint = state.currentQuestion.hint,
                                onSelectOption = viewModel::onQuizOptionSelected,
                                onNextQuestion = viewModel::onNextQuestion
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MathBuddyHeader(
    activeTabIsQuiz: Boolean,
    studyReminderEnabled: Boolean,
    onSelectTab: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = "MathBuddy Icon",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = "MathBuddy",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (studyReminderEnabled) "Daily Practice Active" else "Study & Arithmetic",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                ModePill(
                    label = "Calc",
                    selected = !activeTabIsQuiz,
                    onClick = { onSelectTab(false) },
                    modifier = Modifier.testTag("tab_calculator")
                )
                ModePill(
                    label = "Quiz",
                    selected = activeTabIsQuiz,
                    onClick = { onSelectTab(true) },
                    modifier = Modifier.testTag("tab_quiz")
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "pill_fg"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = fg
        )
    }
}

@Composable
private fun CalculatorPadContent(
    expression: String,
    displayValue: String,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onPercent: () -> Unit,
    onEquals: () -> Unit,
    keySurface: Color,
    operatorSurface: Color,
    accentColor: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression.ifEmpty { "Ready" },
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = displayValue,
                    modifier = Modifier.testTag("calc_display"),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (displayValue.length > 10) 32.sp else 44.sp,
                        lineHeight = 50.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val rows = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val weight = if (key == "0") 2f else 1f
                        val isEquals = key == "="
                        val isOperator = key in setOf("÷", "×", "-", "+", "%")
                        val isClear = key == "C" || key == "⌫"

                        val containerColor = when {
                            isEquals -> accentColor
                            isOperator -> operatorSurface
                            isClear -> MaterialTheme.colorScheme.surface
                            else -> keySurface
                        }
                        val contentColor = when {
                            isEquals -> Color.White
                            isOperator -> MaterialTheme.colorScheme.primary
                            isClear -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        val keyTag = when (key) {
                            "=" -> "calc_key_equals"
                            "C" -> "calc_key_clear"
                            "⌫" -> "calc_key_backspace"
                            "+" -> "calc_key_plus"
                            "-" -> "calc_key_minus"
                            "×" -> "calc_key_multiply"
                            "÷" -> "calc_key_divide"
                            "%" -> "calc_key_percent"
                            "." -> "calc_key_dot"
                            else -> "calc_key_$key"
                        }

                        Surface(
                            modifier = Modifier
                                .weight(weight)
                                .height(68.dp)
                                .testTag(keyTag)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    when (key) {
                                        "C" -> onClear()
                                        "⌫" -> onBackspace()
                                        "%" -> onPercent()
                                        "÷", "×", "-", "+" -> onOperator(key)
                                        "=" -> onEquals()
                                        else -> onDigit(key)
                                    }
                                },
                            color = containerColor,
                            shape = RoundedCornerShape(20.dp),
                            tonalElevation = if (isEquals) 4.dp else 1.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (key == "⌫") {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Backspace",
                                        tint = contentColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = contentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MathQuizContent(
    score: Int,
    prompt: String,
    options: List<Int>,
    correctAnswer: Int,
    selectedAnswer: Int?,
    hint: String,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit
) {
    var showHint by remember(prompt) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Daily Arithmetic Practice",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Score: $score",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Solve this problem",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(20.dp))

                options.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { option ->
                            val isSelected = selectedAnswer == option
                            val isCorrectOption = option == correctAnswer
                            val buttonBg = when {
                                selectedAnswer == null -> MaterialTheme.colorScheme.surfaceVariant
                                isCorrectOption -> Color(0xFFDDF3E4)
                                isSelected && !isCorrectOption -> Color(0xFFFFE5E5)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = selectedAnswer == null) {
                                        onSelectOption(option)
                                    },
                                color = buttonBg,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = option.toString(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { showHint = !showHint }) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (showHint) "Hide Hint" else "Hint",
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }

                    Button(
                        onClick = onNextQuestion,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Next Question")
                    }
                }

                if (showHint) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Tip: Practicing 5 quick math questions every evening improves mental speed!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}
