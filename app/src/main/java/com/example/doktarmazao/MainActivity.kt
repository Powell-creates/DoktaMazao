package com.example.doktamazao

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.doktamazao.navigation.AppNavHost
import com.example.doktamazao.ui.auth.AuthViewModel
import com.example.doktamazao.ui.theme.DoktaMazaoTheme
import com.example.doktamazao.ui.theme.LiveForestBackground
import com.example.doktamazao.util.LanguageManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySavedLanguage()

        setContent {
            DoktaMazaoTheme {
                // Light surface – the live background will show through the cards' transparency
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LiveForestBackground()   // vibrant African savanna
                        val navController = rememberNavController()
                        val authViewModel = AuthViewModel()
                        AppNavHost(navController = navController, authViewModel = authViewModel)
                    }
                }
            }
        }
    }

    private fun applySavedLanguage() {
        val languageManager = LanguageManager(this)
        val lang = runBlocking { languageManager.selectedLanguage.first() }
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        @Suppress("DEPRECATION")
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}