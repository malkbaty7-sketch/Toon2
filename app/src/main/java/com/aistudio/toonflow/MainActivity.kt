package com.aistudio.toonflow

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.toonflow.data.local.SettingsRepository
import com.aistudio.toonflow.data.model.AppLanguage
import com.aistudio.toonflow.ui.ToonflowViewModel
import com.aistudio.toonflow.ui.navigation.ToonflowAppShell
import com.aistudio.toonflow.ui.theme.ToonflowTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val savedLanguage = SettingsRepository.readSavedLanguage(newBase)
        val locale = when (savedLanguage) {
            AppLanguage.ARABIC -> Locale.forLanguageTag("ar")
            AppLanguage.ENGLISH -> Locale.forLanguageTag("en")
            AppLanguage.SYSTEM -> Resources.getSystem().configuration.locales.get(0)
        }
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ToonflowViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            ToonflowTheme(settings = settings) {
                ToonflowAppShell(
                    viewModel = viewModel,
                    onLanguageChanged = { language ->
                        if (language != settings.appLanguage) {
                            viewModel.updateLanguage(language)
                            recreate()
                        }
                    }
                )
            }
        }
    }
}
