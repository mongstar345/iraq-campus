package com.alnahrain.campus.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.alnahrain.campus.data.preferences.AppPreferencesRepository
import com.alnahrain.campus.ui.screens.onboarding.OnboardingScreen
import com.alnahrain.campus.ui.screens.splash.EnhancedSplashScreen
import com.alnahrain.campus.ui.screens.main.MainScreen
import com.alnahrain.campus.ui.theme.CampusTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

/**
 * MainActivity - Main entry point for the Campus app
 * 
 * Handles:
 * - Splash screen with smart messages
 * - Onboarding flow for first-time users
 * - Main app navigation
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private lateinit var preferencesRepository: AppPreferencesRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen before super.onCreate()
        val splash = installSplashScreen()
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize preferences repository
        preferencesRepository = AppPreferencesRepository(this)
        
        setContent {
            CampusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CampusAppFlow(preferencesRepository)
                }
            }
        }
        
        // Keep splash screen visible while loading initial data
        splash.setKeepOnScreenCondition {
            !isAppReady()
        }
    }
    
    /**
     * Check if app is ready to proceed
     * Can be extended to check database, network, etc.
     */
    private fun isAppReady(): Boolean {
        // For now, just return true after a short delay
        // In production, check if essential data is loaded
        return true
    }
}

/**
 * Main app flow controller
 * Manages navigation between splash, onboarding, and main screens
 */
@Composable
fun CampusAppFlow(preferencesRepository: AppPreferencesRepository) {
    var showSplash by remember { mutableStateOf(true) }
    var showOnboarding by remember { mutableStateOf(false) }
    var isFirstLaunch by remember { mutableStateOf(true) }
    
    // Check onboarding status
    LaunchedEffect(Unit) {
        // Small delay to ensure splash shows properly
        delay(100)
        
        // Check if onboarding was completed
        val onboardingCompleted = preferencesRepository.isOnboardingCompletedSync()
        isFirstLaunch = !onboardingCompleted
        
        showSplash = false
        showOnboarding = !onboardingCompleted
    }
    
    when {
        showSplash -> {
            EnhancedSplashScreen(
                isDarkMode = false, // Will be determined by theme
                isFirstLaunch = isFirstLaunch,
                onComplete = {
                    showSplash = false
                }
            )
        }
        showOnboarding -> {
            OnboardingScreen(
                onComplete = {
                    // Mark onboarding as completed
                    kotlinx.coroutines.launch {
                        preferencesRepository.setOnboardingCompleted()
                    }
                    showOnboarding = false
                }
            )
        }
        else -> {
            // Show main app content
            MainScreen()
        }
    }
}
