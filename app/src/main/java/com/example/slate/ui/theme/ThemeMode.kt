package com.example.slate.ui.theme

import android.content.Context
import java.util.Locale

enum class ThemeMode(val label: String) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.name.lowercase(Locale.ROOT) == value } ?: SYSTEM
    }
}

class ThemePreferences(context: Context) {
    private val preferences = context.getSharedPreferences("slate_settings", Context.MODE_PRIVATE)

    fun load(): ThemeMode = ThemeMode.fromStored(preferences.getString("theme", null))

    fun save(mode: ThemeMode) {
        preferences.edit().putString("theme", mode.name.lowercase(Locale.ROOT)).apply()
    }
}
