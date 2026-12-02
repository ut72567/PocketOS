package com.pocketos.app.domain.model

enum class ThemeMode(val label: String) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val displayName: String = "",
    val lastBackupAtMillis: Long? = null
)
