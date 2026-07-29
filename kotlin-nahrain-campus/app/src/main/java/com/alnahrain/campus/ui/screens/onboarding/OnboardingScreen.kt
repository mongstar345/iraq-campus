package com.alnahrain.campus.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alnahrain.campus.ui.theme.*

/**
 * Data class representing an onboarding page
 */
data class OnboardingPage(
    val imageRes: String, // Will be file path for now
    val title: String,
    val description: String
)

/**
 * Onboarding content as specified by user
 */
val onboardingPages = listOf(
    OnboardingPage(
        imageRes = "onboarding1.png",
        title = "مرحبًا بك في Campus",
        description = "منصة أكاديمية ذكية تجمع كل ما تحتاجه في مكان واحد، لتجعل رحلتك التعليمية أكثر تنظيمًا، سهولة، وإنتاجية."
    ),
    OnboardingPage(
        imageRes = "onboarding2.png",
        title = "كل ما يخص حياتك الأكاديمية",
        description = "تابع المحاضرات، الدرجات، الحضور، الإعلانات، والواجبات، مع وصول سريع إلى المحتوى الأكاديمي والخدمات الجامعية من خلال واجهة حديثة وسهلة الاستخدام."
    ),
    OnboardingPage(
        imageRes = "onboarding3.png",
        title = "تعلم بذكاء مع الذكاء الاصطناعي",
        description = "احصل على مساعد أكاديمي متطور يساعدك في فهم المواد، تلخيص المحتوى، البحث عن المصادر العلمية، وتنظيم الدراسة بما يتناسب مع احتياجاتك."
    ),
    OnboardingPage(
        imageRes = "onboarding4.png",
        title = "تجربة تعليمية متكاملة",
        description = "استكشف المكتبة الرقمية، الدورات التدريبية، الاختبارات التفاعلية، أدوات المراجعة، والعديد من المزايا المصممة لتطوير المعرفة والمهارات."
    ),
    OnboardingPage(
        imageRes = "onboarding5.png",
        title = "جاهز للانطلاق؟",
        description = "ابدأ رحلتك مع Campus واستمتع بتجربة أكاديمية حديثة تجمع بين التقنية، المعرفة، والابتكار، لتكون كل خطوة نحو النجاح أكثر سهولة وثقة."
    )
)

/**
 * Onboarding Screen Component
 * 
 * Displays a pager with onboarding pages and navigation indicators
 * 
 * @param onComplete Callback when user completes onboarding
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    var canSkip by remember { mutableStateOf(false) }
    
    // Enable skip button after 2 seconds
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        canSkip = true
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Skip button at top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (canSkip && pagerState.currentPage < onboardingPages.lastIndex) {
                    TextButton(
                        onClick = { onComplete() },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = OnboardingTextSecondary
                        )
                    ) {
                        Text(
                            text = "تخطي",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            
            // Pager with onboarding pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(page = onboardingPages[page])
            }
            
            // Page indicator
            Row(
                modifier = Modifier
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(onboardingPages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (isSelected) 24.dp else 8.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.background(
                                        color = OnboardingIndicatorActive,
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier.background(
                                        color = OnboardingIndicatorInactive,
                                        shape = CircleShape
                                    )
                                }
                            )
                    )
                }
            }
            
            // Next/Get Started button
            Button(
                onClick = {
                    if (pagerState.currentPage < onboardingPages.lastIndex) {
                        kotlinx.coroutines.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onComplete()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryLightMode,
                    contentColor = White
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = if (pagerState.currentPage == onboardingPages.lastIndex) {
                        "ابدأ الآن"
                    } else {
                        "التالي"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Individual onboarding page content
 */
@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Image placeholder - will be replaced with actual image loading
        Box(
            modifier = Modifier
                .size(280.dp)
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            // Using AsyncImage to load the onboarding image
            // Note: You'll need to place the images in res/drawable or use local files
            AsyncImage(
                model = page.imageRes,
                contentDescription = page.title,
                modifier = Modifier.fillMaxSize(),
                placeholder = null,
                error = null
            )
        }
        
        // Title
        Text(
            text = page.title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = OnboardingTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Description
        Text(
            text = page.description,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = OnboardingTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}
