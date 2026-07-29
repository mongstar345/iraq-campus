package com.alnahrain.campus.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alnahrain.campus.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Smart splash messages based on time and user state
 */
sealed class SplashMessage(val text: String) {
    object Morning : SplashMessage("صباح الخير، نتمنى لك يومًا دراسيًا موفقًا. ☀️")
    object Evening : SplashMessage("مساء الخير، مستعد لمواصلة التعلم؟ 🌙")
    object WelcomeBack : SplashMessage("مرحبًا بعودتك! 👋\nيسرنا رؤيتك مجددا")
    object FirstTime : SplashMessage("مرحبًا بك في Campus!")
    object ExamPeriod : SplashMessage("بالتوفيق في امتحاناتك، نحن معك. 💪")
    object MissedYou : SplashMessage("اشتقنا إليك، لنكمل من حيث توقفت. ✨")
}

/**
 * Get appropriate splash message based on current time and user state
 */
fun getSplashMessage(isFirstLaunch: Boolean, daysSinceLastVisit: Int = 0): SplashMessage {
    return when {
        isFirstLaunch -> SplashMessage.FirstTime
        daysSinceLastVisit > 3 -> SplashMessage.MissedYou
        else -> {
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            when {
                hour in 5..11 -> SplashMessage.Morning
                hour in 12..16 -> SplashMessage.WelcomeBack
                hour in 17..21 -> SplashMessage.Evening
                else -> SplashMessage.WelcomeBack
            }
        }
    }
}

/**
 * Enhanced Splash Screen with smart messages and progress indicator
 * 
 * Features:
 * - Shows logo with light/dark mode support
 * - Displays rotating welcome messages
 * - Shows slim progress bar
 * - Smooth fade animations
 * 
 * @param isDarkMode Whether dark mode is enabled
 * @param isFirstLaunch Whether this is the first launch
 * @param onComplete Callback when splash screen completes
 * @param modifier Modifier for the composable
 */
@Composable
fun EnhancedSplashScreen(
    isDarkMode: Boolean = false,
    isFirstLaunch: Boolean = true,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Splash duration based on first launch
    val splashDuration = if (isFirstLaunch) 4000L else 2000L
    
    var currentMessage by remember { mutableStateOf(getSplashMessage(isFirstLaunch)) }
    var progress by remember { mutableStateOf(0f) }
    var showMessage by remember { mutableStateOf(true) }
    
    // Animation specs
    val fadeInSpec = tween<Float>(durationMillis = 800, easing = EaseOutCubic)
    val fadeOutSpec = tween<Float>(durationMillis = 600, easing = EaseInCubic)
    
    // Progress animation
    LaunchedEffect(Unit) {
        val startTime = System.currentTimeMillis()
        val totalDuration = splashDuration
        
        while (System.currentTimeMillis() - startTime < totalDuration) {
            delay(50)
            val elapsed = System.currentTimeMillis() - startTime
            progress = (elapsed.toFloat() / totalDuration).coerceIn(0f, 1f)
        }
        
        onComplete()
    }
    
    // Message rotation
    LaunchedEffect(Unit) {
        val messages = listOf(
            currentMessage,
            SplashMessage.WelcomeBack,
            SplashMessage.MissedYou
        )
        
        var index = 0
        while (true) {
            delay(1500)
            index = (index + 1) % messages.size
            showMessage = false
            delay(600) // Wait for fade out
            currentMessage = messages[index]
            showMessage = true
        }
    }
    
    // Background color based on theme
    val backgroundColor = if (isDarkMode) {
        SplashBackgroundDark
    } else {
        SplashBackgroundLight
    }
    
    val textColor = if (isDarkMode) DarkTextPrimary else LightTextPrimary
    val progressColor = if (isDarkMode) PrimaryDarkMode else PrimaryLightMode
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            // Logo
            AsyncImage(
                model = if (isDarkMode) "logo_darkmode.png" else "logo_litemode.png",
                contentDescription = "Campus Logo",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(16.dp)),
                placeholder = null,
                error = null
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Animated message
            AnimatedVisibility(
                visible = showMessage,
                enter = fadeIn(fadeInSpec),
                exit = fadeOut(fadeOutSpec)
            ) {
                Text(
                    text = currentMessage.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Slim progress bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = progressColor,
                trackColor = if (isDarkMode) DarkBorder else LightBorder
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Loading text
            Text(
                text = "جاري التحميل...",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = textColor.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Simple Splash Screen variant without message rotation
 */
@Composable
fun SimpleSplashScreen(
    isDarkMode: Boolean = false,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val splashDuration = 2000L
    var progress by remember { mutableStateOf(0f) }
    
    val backgroundColor = if (isDarkMode) {
        SplashBackgroundDark
    } else {
        SplashBackgroundLight
    }
    
    val progressColor = if (isDarkMode) PrimaryDarkMode else PrimaryLightMode
    
    LaunchedEffect(Unit) {
        val startTime = System.currentTimeMillis()
        
        while (System.currentTimeMillis() - startTime < splashDuration) {
            delay(50)
            val elapsed = System.currentTimeMillis() - startTime
            progress = (elapsed.toFloat() / splashDuration).coerceIn(0f, 1f)
        }
        
        onComplete()
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            AsyncImage(
                model = if (isDarkMode) "logo_darkmode.png" else "logo_litemode.png",
                contentDescription = "Campus Logo",
                modifier = Modifier.size(180.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Progress bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(3.dp),
                color = progressColor,
                trackColor = if (isDarkMode) DarkBorder else LightBorder
            )
        }
    }
}
