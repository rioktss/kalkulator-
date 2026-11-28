package com.example.core

enum class CalculatorMode {
    STANDARD,
    SCIENTIFIC,
}

enum class AngleMode(val wireName: String, val label: String) {
    DEG("DEG", "DEG"),
    RAD("RAD", "RAD"),
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light"),
}

data class AppSettings(
    val themePreference: ThemePreference = ThemePreference.DARK,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val decimalPrecision: Int = 10,
    val defaultAngleMode: AngleMode = AngleMode.DEG,
    val glassOpacity: Float = 1.0f,
    val blurIntensity: Float = 0.75f,
)

data class CalculatorState(
    val expression: String = "",
    val liveResult: String = "",
    val scientificHint: String? = null,
    val previousExpression: String = "",
    val previousResult: String = "",
    val lastAns: Double = 0.0,
    val hasEvaluated: Boolean = false,
    val errorMessage: String? = null,
    val mode: CalculatorMode = CalculatorMode.STANDARD,
    val angleMode: AngleMode = AngleMode.DEG,
    val isSecondFunctionPage: Boolean = false,
    val memoryHasValue: Boolean = false,
    val memoryFormatted: String = "0",
)

data class ConverterState(
    val catalog: List<UnitCategoryCatalog> = emptyList(),
    val selectedCategoryId: String = "length",
    val fromUnitId: String = "m",
    val toUnitId: String = "km",
    val inputText: String = "1",
    val outputText: String = "0.001",
    val scientificHint: String? = null,
    val errorMessage: String? = null,
)
