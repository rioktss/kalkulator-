package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AngleMode
import com.example.core.CalculatorMode
import com.example.viewmodel.CalculatorViewModel

private data class KeySpec(
    val label: String,
    val tag: String,
    val desc: String,
    val tone: GlassButtonTone,
    val isActive: Boolean = false,
    val isBackspace: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun CalculatorKeypad(
    mode: CalculatorMode,
    angleMode: AngleMode,
    isSecondPage: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
    compactHeight: Boolean = false,
) {
    val colSpacing = if (compactHeight) 8.dp else 12.dp
    val rowSpacing = if (compactHeight) 8.dp else 12.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 10.dp),
    ) {
        // Scientific + Memory/Parentheses Panel (shown cleanly only in Scientific mode)
        AnimatedVisibility(
            visible = mode == CalculatorMode.SCIENTIFIC,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            ScientificKeypadSection(
                angleMode = angleMode,
                isSecondPage = isSecondPage,
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                viewModel = viewModel,
                compactHeight = compactHeight,
            )
        }

        // Pure iPhone 4-Column Circular Button Grid (zero clutter above in Standard mode)
        val circularRows = listOf(
            listOf(
                KeySpec("AC", "key_ac", "All Clear", GlassButtonTone.UTILITY) { viewModel.onClearAll() },
                KeySpec("⁺∕₋", "key_sign", "Toggle sign", GlassButtonTone.UTILITY) { viewModel.onToggleSign() },
                KeySpec("%", "key_percent", "Percent", GlassButtonTone.UTILITY) { viewModel.onPostfix("%") },
                KeySpec("÷", "key_div", "Divide", GlassButtonTone.OPERATOR) { viewModel.onOperator("÷") },
            ),
            listOf(
                KeySpec("7", "key_7", "Seven", GlassButtonTone.NUMERIC) { viewModel.onDigit("7") },
                KeySpec("8", "key_8", "Eight", GlassButtonTone.NUMERIC) { viewModel.onDigit("8") },
                KeySpec("9", "key_9", "Nine", GlassButtonTone.NUMERIC) { viewModel.onDigit("9") },
                KeySpec("×", "key_mul", "Multiply", GlassButtonTone.OPERATOR) { viewModel.onOperator("×") },
            ),
            listOf(
                KeySpec("4", "key_4", "Four", GlassButtonTone.NUMERIC) { viewModel.onDigit("4") },
                KeySpec("5", "key_5", "Five", GlassButtonTone.NUMERIC) { viewModel.onDigit("5") },
                KeySpec("6", "key_6", "Six", GlassButtonTone.NUMERIC) { viewModel.onDigit("6") },
                KeySpec("−", "key_sub", "Subtract", GlassButtonTone.OPERATOR) { viewModel.onOperator("-") },
            ),
            listOf(
                KeySpec("1", "key_1", "One", GlassButtonTone.NUMERIC) { viewModel.onDigit("1") },
                KeySpec("2", "key_2", "Two", GlassButtonTone.NUMERIC) { viewModel.onDigit("2") },
                KeySpec("3", "key_3", "Three", GlassButtonTone.NUMERIC) { viewModel.onDigit("3") },
                KeySpec("+", "key_add", "Add", GlassButtonTone.OPERATOR) { viewModel.onOperator("+") },
            ),
            listOf(
                KeySpec("⌫", "key_del", stringResource(R.string.cd_backspace), GlassButtonTone.NUMERIC, isBackspace = true) { viewModel.onBackspace() },
                KeySpec("0", "key_0", "Zero", GlassButtonTone.NUMERIC) { viewModel.onDigit("0") },
                KeySpec(".", "key_dot", "Decimal point", GlassButtonTone.NUMERIC) { viewModel.onDigit(".") },
                KeySpec("=", "key_eq", "Equals", GlassButtonTone.EQUALS) { viewModel.onEquals() },
            ),
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val widthPerCircle = (maxWidth - colSpacing * 3) / 4f
            val maxCircleCap = when {
                compactHeight && mode == CalculatorMode.SCIENTIFIC -> 48.dp
                compactHeight -> 56.dp
                mode == CalculatorMode.SCIENTIFIC -> 54.dp
                else -> 82.dp
            }
            val circleSize = minOf(widthPerCircle, maxCircleCap).coerceAtLeast(48.dp)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(rowSpacing),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                circularRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                GlassButton(
                                    onClick = key.onClick,
                                    tone = key.tone,
                                    shape = CircleShape,
                                    testTag = key.tag,
                                    contentDescription = key.desc,
                                    hapticEnabled = hapticEnabled,
                                    soundEnabled = soundEnabled,
                                    modifier = Modifier.size(circleSize),
                                ) {
                                    if (key.isBackspace) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = key.desc,
                                            modifier = Modifier.size(if (circleSize < 56.dp) 20.dp else 23.dp),
                                        )
                                    } else {
                                        val isOpOrEq = key.tone == GlassButtonTone.OPERATOR || key.tone == GlassButtonTone.EQUALS
                                        Text(
                                            text = key.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = when {
                                                    circleSize < 56.dp && key.label.length > 1 -> 16.sp
                                                    circleSize < 56.dp -> 21.sp
                                                    key.label.length >= 3 -> 20.sp
                                                    isOpOrEq -> 31.sp
                                                    else -> 28.sp
                                                },
                                                fontWeight = when {
                                                    key.tone == GlassButtonTone.EQUALS || key.tone == GlassButtonTone.OPERATOR -> FontWeight.Medium
                                                    key.tone == GlassButtonTone.UTILITY -> FontWeight.Medium
                                                    else -> FontWeight.Normal
                                                },
                                            ),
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
}

@Composable
private fun ScientificKeypadSection(
    angleMode: AngleMode,
    isSecondPage: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    viewModel: CalculatorViewModel,
    compactHeight: Boolean,
) {
    // Row 0: Memory (MC, MR, M+, M-, MS) + Parentheses ( ) cleanly placed inside Scientific mode
    val memoryAndParens = listOf(
        KeySpec("MC", "mem_mc", "Memory Clear", GlassButtonTone.FUNCTION) { viewModel.onMemoryAction("MC") },
        KeySpec("MR", "mem_mr", "Memory Recall", GlassButtonTone.FUNCTION) { viewModel.onMemoryAction("MR") },
        KeySpec("M+", "mem_m+", "Memory Add", GlassButtonTone.FUNCTION) { viewModel.onMemoryAction("M+") },
        KeySpec("M-", "mem_m-", "Memory Subtract", GlassButtonTone.FUNCTION) { viewModel.onMemoryAction("M-") },
        KeySpec("MS", "mem_ms", "Memory Store", GlassButtonTone.FUNCTION) { viewModel.onMemoryAction("MS") },
        KeySpec("(", "key_lparen", "Open parenthesis", GlassButtonTone.FUNCTION) { viewModel.onParenthesis("(") },
        KeySpec(")", "key_rparen", "Close parenthesis", GlassButtonTone.FUNCTION) { viewModel.onParenthesis(")") },
    )

    val rows = listOf(
        listOf(
            KeySpec(
                label = "2nd",
                tag = "sci_2nd",
                desc = "Second functions",
                tone = GlassButtonTone.FUNCTION,
                isActive = isSecondPage,
            ) { viewModel.toggleSecondFunctionPage() },
            KeySpec(
                label = angleMode.label,
                tag = "sci_angle",
                desc = "Toggle angle mode",
                tone = GlassButtonTone.FUNCTION,
                isActive = true,
            ) { viewModel.toggleAngleMode() },
            KeySpec(
                label = if (isSecondPage) "asin" else "sin",
                tag = if (isSecondPage) "sci_asin" else "sci_sin",
                desc = if (isSecondPage) "Inverse sine" else "Sine",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onFunction(if (isSecondPage) "asin(" else "sin(") },
            KeySpec(
                label = if (isSecondPage) "acos" else "cos",
                tag = if (isSecondPage) "sci_acos" else "sci_cos",
                desc = if (isSecondPage) "Inverse cosine" else "Cosine",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onFunction(if (isSecondPage) "acos(" else "cos(") },
            KeySpec(
                label = if (isSecondPage) "atan" else "tan",
                tag = if (isSecondPage) "sci_atan" else "sci_tan",
                desc = if (isSecondPage) "Inverse tangent" else "Tangent",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onFunction(if (isSecondPage) "atan(" else "tan(") },
        ),
        listOf(
            KeySpec(
                label = if (isSecondPage) "sinh" else "x²",
                tag = if (isSecondPage) "sci_sinh" else "sci_sq",
                desc = if (isSecondPage) "Hyperbolic sine" else "Square",
                tone = GlassButtonTone.FUNCTION,
            ) {
                if (isSecondPage) viewModel.onFunction("sinh(") else viewModel.onPostfix("²")
            },
            KeySpec(
                label = if (isSecondPage) "cosh" else "x³",
                tag = if (isSecondPage) "sci_cosh" else "sci_cube",
                desc = if (isSecondPage) "Hyperbolic cosine" else "Cube",
                tone = GlassButtonTone.FUNCTION,
            ) {
                if (isSecondPage) viewModel.onFunction("cosh(") else viewModel.onPostfix("³")
            },
            KeySpec(
                label = if (isSecondPage) "tanh" else "xʸ",
                tag = if (isSecondPage) "sci_tanh" else "sci_pow",
                desc = if (isSecondPage) "Hyperbolic tangent" else "Power",
                tone = GlassButtonTone.FUNCTION,
            ) {
                if (isSecondPage) viewModel.onFunction("tanh(") else viewModel.onOperator("^")
            },
            KeySpec(
                label = if (isSecondPage) "10ˣ" else "log₁₀",
                tag = if (isSecondPage) "sci_pow10" else "sci_log10",
                desc = if (isSecondPage) "10 to the power x" else "Log base 10",
                tone = GlassButtonTone.FUNCTION,
            ) {
                viewModel.onFunction(if (isSecondPage) "pow10(" else "log10(")
            },
            KeySpec(
                label = if (isSecondPage) "eˣ" else "ln",
                tag = if (isSecondPage) "sci_exp" else "sci_ln",
                desc = if (isSecondPage) "Exponential" else "Natural log",
                tone = GlassButtonTone.FUNCTION,
            ) {
                viewModel.onFunction(if (isSecondPage) "exp(" else "ln(")
            },
        ),
        listOf(
            KeySpec(
                label = if (isSecondPage) "∛x" else "√x",
                tag = if (isSecondPage) "sci_cbrt" else "sci_sqrt",
                desc = if (isSecondPage) "Cube root" else "Square root",
                tone = GlassButtonTone.FUNCTION,
            ) {
                viewModel.onFunction(if (isSecondPage) "cbrt(" else "sqrt(")
            },
            KeySpec(
                label = "1/x",
                tag = "sci_inv",
                desc = "Reciprocal",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onReciprocal() },
            KeySpec(
                label = "x!",
                tag = "sci_fact",
                desc = "Factorial",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onPostfix("!") },
            KeySpec(
                label = "|x|",
                tag = "sci_abs",
                desc = "Absolute value",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onFunction("abs(") },
            KeySpec(
                label = "mod",
                tag = "sci_mod",
                desc = "Modulus",
                tone = GlassButtonTone.FUNCTION,
            ) { viewModel.onOperator(" mod ") },
        ),
        listOf(
            KeySpec("π", "sci_pi", "Pi constant", GlassButtonTone.FUNCTION) { viewModel.onConstant("π") },
            KeySpec("e", "sci_e", "Euler constant", GlassButtonTone.FUNCTION) { viewModel.onConstant("e") },
            KeySpec("EE", "sci_ee", "Scientific notation", GlassButtonTone.FUNCTION) { viewModel.onScientificExponent() },
            KeySpec("ans", "sci_ans", "Previous answer", GlassButtonTone.FUNCTION) { viewModel.onConstant("ans") },
            KeySpec("10ⁿ", "sci_10n", "Power of 10", GlassButtonTone.FUNCTION) { viewModel.onFunction("pow10(") },
        ),
    )

    val rowHeight = if (compactHeight) 34.dp else 38.dp
    val spacing = if (compactHeight) 5.dp else 6.dp

    Column(
        modifier = Modifier.padding(bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            memoryAndParens.forEach { key ->
                GlassButton(
                    onClick = key.onClick,
                    tone = key.tone,
                    shape = CircleShape,
                    testTag = key.tag,
                    contentDescription = key.desc,
                    hapticEnabled = hapticEnabled,
                    soundEnabled = soundEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Text(
                        text = key.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        maxLines = 1,
                    )
                }
            }
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { key ->
                    GlassButton(
                        onClick = key.onClick,
                        tone = key.tone,
                        shape = CircleShape,
                        testTag = key.tag,
                        contentDescription = key.desc,
                        hapticEnabled = hapticEnabled,
                        soundEnabled = soundEnabled,
                        isActive = key.isActive,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Text(
                            text = key.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (key.label.length >= 4) 11.sp else 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
