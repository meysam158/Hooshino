package com.aibuddy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aibuddy.app.ui.AiBuddyNavHost
import com.aibuddy.app.ui.MainViewModel
import com.aibuddy.app.ui.MainViewModelFactory
import com.aibuddy.app.ui.theme.AiBuddyTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        Locale.setDefault(Locale("fa", "IR"))
        enableEdgeToEdge()

        val app = application as AiBuddyApplication
        val factory = MainViewModelFactory(
            context = applicationContext,
            database = app.database,
            prefsRepository = app.prefsRepository,
            gamificationRepository = app.gamificationRepository,
            aiLabRepository = app.aiLabRepository
        )

        setContent {
            AiBuddyTheme {
                val vm: MainViewModel = viewModel(factory = factory)
                AiBuddyNavHost(viewModel = vm)
            }
        }
    }
}
