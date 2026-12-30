package com.example.slate.domain.settings

interface ThemeSettingsRepository {
    fun loadTheme(): ThemeMode
    fun saveTheme(mode: ThemeMode)
    fun loadFontSize(): Int
    fun saveFontSize(sizeSp: Int)
}
