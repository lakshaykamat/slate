package com.example.slate.domain.settings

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
