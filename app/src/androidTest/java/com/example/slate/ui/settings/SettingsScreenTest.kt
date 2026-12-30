package com.example.slate.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.slate.ui.theme.SlateTheme
import com.example.slate.domain.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectingThemeUpdatesChoice() {
        var mode by mutableStateOf(ThemeMode.SYSTEM)
        compose.setContent {
            SlateTheme(themeMode = mode) {
                SettingsScreen(mode, { mode = it }, {})
            }
        }
        compose.onNodeWithText("Dark").performClick()
        compose.runOnIdle { assertEquals(ThemeMode.DARK, mode) }
        compose.onNodeWithText("Light").performClick()
        compose.runOnIdle { assertEquals(ThemeMode.LIGHT, mode) }
    }
}
