package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.AngleMode
import com.example.core.AppSettings
import com.example.core.CalculatorMode
import com.example.core.CalculatorState
import com.example.core.ConverterState
import com.example.core.RustResult
import com.example.core.ThemePreference
import com.example.data.database.HistoryEntity
import com.example.data.repository.CalculatorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculatorViewModel(
    private val repository: CalculatorRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings(),
        )

    val history: StateFlow<List<HistoryEntity>> = repository.historyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _calcState = MutableStateFlow(CalculatorState())
    val calcState: StateFlow<CalculatorState> = _calcState.asStateFlow()

    private val _converterState = MutableStateFlow(ConverterState())
    val converterState: StateFlow<ConverterState> = _converterState.asStateFlow()

    init {
        viewModelScope.launch {
            val initialSettings = repository.settingsFlow.first()
            _calcState.update { it.copy(angleMode = initialSettings.defaultAngleMode) }
            syncMemoryState(initialSettings.decimalPrecision)
            loadUnitCatalog(initialSettings.decimalPrecision)
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { latest ->
                refreshLivePreview(_calcState.value.expression, _calcState.value.angleMode, latest.decimalPrecision)
                recomputeConversion(latest.decimalPrecision)
            }
        }
    }

    private fun loadUnitCatalog(precision: Int) {
        when (val res = repository.getUnitCatalog()) {
            is RustResult.Success -> {
                val catalog = res.data
                val firstCat = catalog.firstOrNull()
                val fromUnit = firstCat?.units?.getOrNull(2)?.id ?: firstCat?.units?.firstOrNull()?.id ?: "m"
                val toUnit = firstCat?.units?.getOrNull(3)?.id ?: firstCat?.units?.lastOrNull()?.id ?: "km"
                _converterState.update {
                    it.copy(
                        catalog = catalog,
                        selectedCategoryId = firstCat?.id ?: "length",
                        fromUnitId = fromUnit,
                        toUnitId = toUnit,
                    )
                }
                recomputeConversion(precision)
            }
            is RustResult.Error -> {
                _converterState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    private fun syncMemoryState(precision: Int) {
        when (val res = repository.memoryOp("GET", 0.0, precision)) {
            is RustResult.Success -> {
                _calcState.update {
                    it.copy(
                        memoryHasValue = res.data.hasValue,
                        memoryFormatted = res.data.formatted,
                    )
                }
            }
            is RustResult.Error -> Unit
        }
    }

    fun toggleMode() {
        _calcState.update { state ->
            val next = if (state.mode == CalculatorMode.STANDARD) {
                CalculatorMode.SCIENTIFIC
            } else {
                CalculatorMode.STANDARD
            }
            state.copy(mode = next)
        }
    }

    fun setMode(mode: CalculatorMode) {
        _calcState.update { it.copy(mode = mode) }
    }

    fun toggleAngleMode() {
        val precision = settings.value.decimalPrecision
        _calcState.update { state ->
            val next = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
            state.copy(angleMode = next)
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, precision)
    }

    fun toggleSecondFunctionPage() {
        _calcState.update { it.copy(isSecondFunctionPage = !it.isSecondFunctionPage) }
    }

    fun onDigit(digit: String) {
        _calcState.update { state ->
            val base = if (state.hasEvaluated) "" else state.expression
            if (digit == ".") {
                val lastToken = extractTrailingNumberToken(base)
                if (lastToken.contains('.')) return@update state
                val prefix = if (lastToken.isEmpty()) "0." else "."
                val updated = base + prefix
                state.copy(
                    expression = updated,
                    hasEvaluated = false,
                    errorMessage = null,
                )
            } else {
                val updated = if (base == "0") digit else base + digit
                state.copy(
                    expression = updated,
                    hasEvaluated = false,
                    errorMessage = null,
                )
            }
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onOperator(op: String) {
        _calcState.update { state ->
            val base = state.expression
            if (base.isEmpty()) {
                return@update if (op == "-") {
                    state.copy(expression = "-", hasEvaluated = false, errorMessage = null)
                } else {
                    state
                }
            }
            val lastChar = base.last()
            val updated = if (isBinaryOperatorChar(lastChar) && op != "-") {
                base.dropLast(1) + op
            } else if (lastChar == '-' && op == "-") {
                base
            } else if (lastChar == '(' && op != "-") {
                base
            } else {
                base + op
            }
            state.copy(
                expression = updated,
                hasEvaluated = false,
                errorMessage = null,
            )
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onPostfix(symbol: String) {
        _calcState.update { state ->
            val base = state.expression
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (isBinaryOperatorChar(last) || last == '(') return@update state
            state.copy(
                expression = base + symbol,
                hasEvaluated = false,
                errorMessage = null,
            )
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onFunction(funcPrefix: String) {
        _calcState.update { state ->
            val base = if (state.hasEvaluated) "" else state.expression
            state.copy(
                expression = base + funcPrefix,
                hasEvaluated = false,
                errorMessage = null,
            )
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onConstant(constant: String) {
        _calcState.update { state ->
            val base = if (state.hasEvaluated) "" else state.expression
            state.copy(
                expression = base + constant,
                hasEvaluated = false,
                errorMessage = null,
            )
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onParenthesis(paren: String) {
        _calcState.update { state ->
            val base = if (state.hasEvaluated && paren == "(") "" else state.expression
            if (paren == ")") {
                val opens = base.count { it == '(' }
                val closes = base.count { it == ')' }
                if (opens <= closes || base.isEmpty() || base.last() == '(' || isBinaryOperatorChar(base.last())) {
                    return@update state
                }
            }
            state.copy(
                expression = base + paren,
                hasEvaluated = false,
                errorMessage = null,
            )
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onToggleSign() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update state.copy(expression = "-", hasEvaluated = false, errorMessage = null)
            }
            if (expr == "-") {
                return@update state.copy(expression = "", hasEvaluated = false, errorMessage = null)
            }

            // Toggle (-number) back to number
            val wrappedNegRegex = Regex("""\(-(\d*\.?\d+(?:[eE][+-]?\d+)?)\)$""")
            val wrappedMatch = wrappedNegRegex.find(expr)
            if (wrappedMatch != null) {
                val innerNum = wrappedMatch.groupValues[1]
                val updated = expr.removeRange(wrappedMatch.range) + innerNum
                return@update state.copy(expression = updated, hasEvaluated = false, errorMessage = null)
            }

            // Toggle leading -number back to number
            val leadingNegRegex = Regex("""^-(\d*\.?\d+(?:[eE][+-]?\d+)?)$""")
            val leadingMatch = leadingNegRegex.find(expr)
            if (leadingMatch != null) {
                return@update state.copy(
                    expression = leadingMatch.groupValues[1],
                    hasEvaluated = false,
                    errorMessage = null,
                )
            }

            // Toggle trailing unsigned number to (-number) or -number if sole token
            val trailingNumRegex = Regex("""(\d*\.?\d+(?:[eE][+-]?\d+)?)$""")
            val numMatch = trailingNumRegex.find(expr)
            if (numMatch != null) {
                val num = numMatch.groupValues[1]
                val updated = if (numMatch.range.first == 0) {
                    "-$num"
                } else {
                    expr.removeRange(numMatch.range) + "(-$num)"
                }
                return@update state.copy(expression = updated, hasEvaluated = false, errorMessage = null)
            }

            state
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onReciprocal() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update state
            val updated = "inv($expr)"
            state.copy(expression = updated, hasEvaluated = false, errorMessage = null)
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onScientificExponent() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty() || !expr.last().isDigit()) return@update state
            // Prevent duplicate E inside the same number
            val token = extractTrailingNumberToken(expr)
            if (token.contains('e', ignoreCase = true)) return@update state
            state.copy(expression = expr + "e", hasEvaluated = false, errorMessage = null)
        }
    }

    fun onBackspace() {
        _calcState.update { state ->
            if (state.hasEvaluated) {
                return@update state.copy(
                    expression = "",
                    liveResult = "",
                    scientificHint = null,
                    hasEvaluated = false,
                    errorMessage = null,
                )
            }
            val expr = state.expression
            if (expr.isEmpty()) return@update state

            val functionSuffixes = listOf(
                "asinh(", "acosh(", "atanh(",
                "asin(", "acos(", "atan(",
                "sinh(", "cosh(", "tanh(",
                "log10(", "cbrt(", "sqrt(",
                "pow10(", "sin(", "cos(",
                "tan(", "abs(", "exp(",
                "inv(", "ln(", " mod ",
            )
            val matched = functionSuffixes.firstOrNull { expr.endsWith(it) }
            val updated = if (matched != null) {
                expr.dropLast(matched.length)
            } else {
                expr.dropLast(1)
            }
            state.copy(expression = updated, errorMessage = null)
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, settings.value.decimalPrecision)
    }

    fun onClearAll() {
        _calcState.update { state ->
            state.copy(
                expression = "",
                liveResult = "",
                scientificHint = null,
                hasEvaluated = false,
                errorMessage = null,
            )
        }
    }

    fun onEquals() {
        val state = _calcState.value
        if (state.expression.isBlank()) return
        val balanced = autoCloseParentheses(state.expression)
        val precision = settings.value.decimalPrecision

        when (val res = repository.evaluate(balanced, state.angleMode, state.lastAns, precision)) {
            is RustResult.Success -> {
                val output = res.data
                _calcState.update {
                    it.copy(
                        previousExpression = balanced,
                        previousResult = output.formatted,
                        expression = output.formatted,
                        liveResult = "",
                        scientificHint = output.scientificNotation,
                        lastAns = output.value,
                        hasEvaluated = true,
                        errorMessage = null,
                    )
                }
                viewModelScope.launch {
                    repository.saveHistory(balanced, output.formatted, state.angleMode)
                }
            }
            is RustResult.Error -> {
                _calcState.update {
                    it.copy(
                        errorMessage = res.message,
                        liveResult = "",
                    )
                }
            }
        }
    }

    fun onMemoryAction(op: String) {
        val precision = settings.value.decimalPrecision
        val state = _calcState.value

        if (op == "MC") {
            when (val res = repository.memoryOp("MC", 0.0, precision)) {
                is RustResult.Success -> {
                    _calcState.update {
                        it.copy(
                            memoryHasValue = res.data.hasValue,
                            memoryFormatted = res.data.formatted,
                        )
                    }
                }
                is RustResult.Error -> {
                    _calcState.update { it.copy(errorMessage = res.message) }
                }
            }
            return
        }

        if (op == "MR") {
            when (val res = repository.memoryOp("MR", 0.0, precision)) {
                is RustResult.Success -> {
                    if (res.data.hasValue) {
                        _calcState.update { current ->
                            val base = if (current.hasEvaluated) "" else current.expression
                            val updated = base + res.data.formatted
                            current.copy(
                                expression = updated,
                                hasEvaluated = false,
                                errorMessage = null,
                                memoryHasValue = true,
                                memoryFormatted = res.data.formatted,
                            )
                        }
                        val latest = _calcState.value
                        refreshLivePreview(latest.expression, latest.angleMode, precision)
                    }
                }
                is RustResult.Error -> {
                    _calcState.update { it.copy(errorMessage = res.message) }
                }
            }
            return
        }

        // MS, M+, M-
        val operandResult = if (state.expression.isBlank()) {
            RustResult.Success(state.lastAns)
        } else {
            val balanced = autoCloseParentheses(state.expression)
            when (val eval = repository.evaluate(balanced, state.angleMode, state.lastAns, precision)) {
                is RustResult.Success -> RustResult.Success(eval.data.value)
                is RustResult.Error -> eval
            }
        }

        when (operandResult) {
            is RustResult.Success -> {
                when (val memRes = repository.memoryOp(op, operandResult.data, precision)) {
                    is RustResult.Success -> {
                        _calcState.update {
                            it.copy(
                                memoryHasValue = memRes.data.hasValue,
                                memoryFormatted = memRes.data.formatted,
                                errorMessage = null,
                            )
                        }
                    }
                    is RustResult.Error -> {
                        _calcState.update { it.copy(errorMessage = memRes.message) }
                    }
                }
            }
            is RustResult.Error -> {
                _calcState.update { it.copy(errorMessage = operandResult.message) }
            }
        }
    }

    fun applyHistoryEntry(item: HistoryEntity, useExpression: Boolean = false) {
        val precision = settings.value.decimalPrecision
        _calcState.update { state ->
            val valueToInsert = if (useExpression) item.expression else item.result
            state.copy(
                expression = valueToInsert,
                previousExpression = item.expression,
                previousResult = item.result,
                hasEvaluated = !useExpression,
                errorMessage = null,
            )
        }
        val current = _calcState.value
        refreshLivePreview(current.expression, current.angleMode, precision)
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    // Unit Converter Actions
    fun selectConverterCategory(categoryId: String) {
        val category = _converterState.value.catalog.firstOrNull { it.id == categoryId } ?: return
        val fromId = category.units.firstOrNull()?.id ?: return
        val toId = category.units.getOrNull(1)?.id ?: fromId
        _converterState.update {
            it.copy(
                selectedCategoryId = categoryId,
                fromUnitId = fromId,
                toUnitId = toId,
                errorMessage = null,
            )
        }
        recomputeConversion(settings.value.decimalPrecision)
    }

    fun selectFromUnit(unitId: String) {
        _converterState.update { it.copy(fromUnitId = unitId, errorMessage = null) }
        recomputeConversion(settings.value.decimalPrecision)
    }

    fun selectToUnit(unitId: String) {
        _converterState.update { it.copy(toUnitId = unitId, errorMessage = null) }
        recomputeConversion(settings.value.decimalPrecision)
    }

    fun swapConverterUnits() {
        _converterState.update {
            it.copy(
                fromUnitId = it.toUnitId,
                toUnitId = it.fromUnitId,
                errorMessage = null,
            )
        }
        recomputeConversion(settings.value.decimalPrecision)
    }

    fun onConverterKey(key: String) {
        _converterState.update { state ->
            val cur = state.inputText
            val updated = when (key) {
                "AC" -> "0"
                "DEL" -> {
                    if (cur.length <= 1 || (cur.length == 2 && cur.startsWith("-"))) "0"
                    else cur.dropLast(1)
                }
                "+/-" -> {
                    when {
                        cur == "0" -> "0"
                        cur.startsWith("-") -> cur.drop(1)
                        else -> "-$cur"
                    }
                }
                "." -> {
                    if (cur.contains('.')) cur else "$cur."
                }
                else -> {
                    if (cur == "0") key else if (cur == "-0") "-$key" else cur + key
                }
            }
            state.copy(inputText = updated, errorMessage = null)
        }
        recomputeConversion(settings.value.decimalPrecision)
    }

    private fun recomputeConversion(precision: Int) {
        val state = _converterState.value
        val numeric = state.inputText.toDoubleOrNull()
        if (numeric == null) {
            _converterState.update { it.copy(outputText = "—", scientificHint = null) }
            return
        }
        when (
            val res = repository.convertUnit(
                category = state.selectedCategoryId,
                fromUnit = state.fromUnitId,
                toUnit = state.toUnitId,
                value = numeric,
                precision = precision,
            )
        ) {
            is RustResult.Success -> {
                _converterState.update {
                    it.copy(
                        outputText = res.data.formatted,
                        scientificHint = res.data.scientificNotation,
                        errorMessage = null,
                    )
                }
            }
            is RustResult.Error -> {
                _converterState.update {
                    it.copy(
                        outputText = "—",
                        errorMessage = res.message,
                    )
                }
            }
        }
    }

    // Settings Actions
    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { repository.setThemePreference(theme) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setDecimalPrecision(precision: Int) {
        viewModelScope.launch { repository.setDecimalPrecision(precision) }
    }

    fun setDefaultAngleMode(mode: AngleMode) {
        viewModelScope.launch { repository.setDefaultAngleMode(mode) }
        _calcState.update { it.copy(angleMode = mode) }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch { repository.setGlassOpacity(opacity) }
    }

    fun setBlurIntensity(intensity: Float) {
        viewModelScope.launch { repository.setBlurIntensity(intensity) }
    }

    private fun refreshLivePreview(expression: String, angleMode: AngleMode, precision: Int) {
        if (expression.isBlank()) {
            _calcState.update { it.copy(liveResult = "", scientificHint = null) }
            return
        }
        val balanced = autoCloseParentheses(expression)
        // Avoid showing redundant "= 5" for a plain literal
        if (balanced.toDoubleOrNull() != null && !balanced.contains('e', ignoreCase = true)) {
            _calcState.update { it.copy(liveResult = "", scientificHint = null) }
            return
        }

        val lastAns = _calcState.value.lastAns
        when (val res = repository.evaluate(balanced, angleMode, lastAns, precision)) {
            is RustResult.Success -> {
                val formatted = res.data.formatted
                _calcState.update {
                    it.copy(
                        liveResult = if (formatted == expression) "" else formatted,
                        scientificHint = res.data.scientificNotation,
                    )
                }
            }
            is RustResult.Error -> {
                _calcState.update { it.copy(liveResult = "", scientificHint = null) }
            }
        }
    }

    private fun autoCloseParentheses(expr: String): String {
        val opens = expr.count { it == '(' }
        val closes = expr.count { it == ')' }
        return if (opens > closes) expr + ")".repeat(opens - closes) else expr
    }

    private fun isBinaryOperatorChar(c: Char): Boolean {
        return c == '+' || c == '-' || c == '−' || c == '×' || c == '*' || c == '÷' || c == '/' || c == '^'
    }

    private fun extractTrailingNumberToken(expr: String): String {
        val match = Regex("""[0-9.eE+-]+$""").find(expr)
        return match?.value ?: ""
    }

    class Factory(private val repository: CalculatorRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(repository) as T
        }
    }
}
