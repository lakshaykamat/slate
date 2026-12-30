package com.example.slate.data.settings

import android.content.Context
import androidx.core.content.edit
import com.example.slate.domain.settings.ThemeMode
import com.example.slate.domain.settings.ThemeSettingsRepository
import java.util.Locale

class ThemePreferences(context: Context) : ThemeSettingsRepository {
    private val preferences = context.getSharedPreferences("slate_settings", Context.MODE_PRIVATE)

    override fun loadTheme(): ThemeMode = ThemeMode.fromStored(preferences.getString("theme", null))

    override fun saveTheme(mode: ThemeMode) {
        preferences.edit { putString("theme", mode.name.lowercase(Locale.ROOT)) }
    }

    override fun loadFontSize(): Int = preferences.getInt("note_font_size", 16).coerceIn(12, 24)

    override fun saveFontSize(sizeSp: Int) {
        preferences.edit { putInt("note_font_size", sizeSp.coerceIn(12, 24)) }
    }
}
