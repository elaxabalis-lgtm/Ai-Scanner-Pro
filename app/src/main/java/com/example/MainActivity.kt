package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ScannerViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: ScannerViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val isDarkState by viewModel.isDarkMode.collectAsStateWithLifecycle()
      
      MyApplicationTheme(darkTheme = isDarkState) {
        Surface(modifier = Modifier.fillMaxSize()) {
          val activeScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

          AnimatedContent(
            targetState = activeScreen,
            transitionSpec = {
              fadeIn() togetherWith fadeOut()
            },
            label = "ScreenTransition"
          ) { screen ->
            when (screen) {
              AppScreen.Splash -> SplashScreen(viewModel = viewModel)
              AppScreen.Onboarding -> OnboardingScreen(viewModel = viewModel)
              AppScreen.Login -> LoginScreen(viewModel = viewModel)
              AppScreen.Register -> RegisterScreen(viewModel = viewModel)
              AppScreen.Dashboard -> DashboardScreen(viewModel = viewModel)
              AppScreen.Scanner -> ScannerScreen(viewModel = viewModel)
              AppScreen.Ocr -> OcrScreen(viewModel = viewModel)
              AppScreen.PdfTools -> PdfToolsScreen(viewModel = viewModel)
              AppScreen.AiAssistant -> AiAssistantScreen(viewModel = viewModel)
              AppScreen.ObjectCounter -> ObjectCounterScreen(viewModel = viewModel)
              AppScreen.Signature -> SignatureScreen(viewModel = viewModel)
              AppScreen.Profile -> ProfileScreen(viewModel = viewModel)
              AppScreen.Subscription -> SubscriptionScreen(viewModel = viewModel)
              AppScreen.Settings -> SettingsScreen(viewModel = viewModel)
              else -> SplashScreen(viewModel = viewModel)
            }
          }
        }
      }
    }
  }
}

