package com.samrat.sika.data

data class AppSettings(
    val themeMode: String = "system",
    val accent: String = "violet",
    val speechLanguage: String = "en-US",
    val onboardingComplete: Boolean = false,
)
