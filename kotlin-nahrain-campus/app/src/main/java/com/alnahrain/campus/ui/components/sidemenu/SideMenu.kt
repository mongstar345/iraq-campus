package com.alnahrain.campus.ui.components.sidemenu

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alnahrain.campus.ui.theme.PrimaryBlue
import com.alnahrain.campus.ui.theme.SurfaceDark

/**
 * القائمة الجانبية للتطبيق - Side Menu
 * 
 * تحتوي على:
 * 1. الملف الشخصي (مع الصورة والاسم والدور)
 * 2. التنقل الرئيسي (الصفحة الرئيسية، الداشبورد، الكورسات، المكتبة، الرسائل)
 * 3. خدمات الحرم الجامعي (الأندية، الأخبار، الفعاليات، الخريطة، الإنجازات، مركز التوظيف)
 * 4. النظام (الإعدادات، المساعدة، تسجيل الخروج)
 * 
 * التصميم:
 * - خلفية متدرجة (أخضر → تركواز → أزرق سماوي)
 * - تحديد العنصر النشط باللون Primary Blue
 * - تأثيرات Hover سلسة
 * - Badges للإشعارات غير المقروءة
 */

data class MenuItem(
    val id: String,
    val label: String,
    val icon: Any, // سنستخدم Icons من Material
    val badge: Int? = null,
    val isSectionHeader: Boolean = false
)

@Composable
fun SideMenu(
    isOpen: Boolean,
    onClose: () -> Unit,
    onNavigate: (String) -> Unit,
    activeTab: String,
    userName: String = "Mustafa Ahmed",
    userRole: String = "St.",
    userProfileImage: String? = null
) {
    // حالة الانيميشن
    val transition = updateTransition(targetState = isOpen, label = "sideMenu")
    
    val offsetX by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                spring(stiffness = Spring.StiffnessMediumLow)
            } else {
                spring(stiffness = Spring.StiffnessMediumLow)
            }
        },
        label = "offsetX"
    ) { state ->
        if (state) 0f else -800f
    }
    
    val alpha by transition.animateFloat(
        transitionSpec = {
            tween(durationMillis = 300)
        },
        label = "alpha"
    ) { state ->
        if (state) 1f else 0f
    }
    
    // Overlay
    if (isOpen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onClose() }
        )
    }
    
    // القائمة الجانبية
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp)
            .offset { androidx.compose.ui.geometry.Offset(offsetX, 0f) }
            .alpha(alpha)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF16A34A), // أخضر
                        Color(0xFF0D9488), // تركواز
                        Color(0xFF0EA5E9)  // أزرق سماوي
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // قسم الملف الشخصي
            ProfileSection(
                userName = userName,
                userRole = userRole,
                userProfileImage = userProfileImage
            )
            
            Divider(
                color = Color.White.copy(alpha = 0.3f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            // التنقل الرئيسي
            MainNavigation(
                activeTab = activeTab,
                onNavigate = { 
                    onNavigate(it)
                    onClose()
                }
            )
            
            Divider(
                color = Color.White.copy(alpha = 0.3f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            // خدمات الحرم الجامعي
            CampusServices(
                activeTab = activeTab,
                onNavigate = { 
                    onNavigate(it)
                    onClose()
                }
            )
            
            Divider(
                color = Color.White.copy(alpha = 0.3f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            // نظام
            SystemMenu(
                onNavigate = { 
                    onNavigate(it)
                    onClose()
                }
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Footer
            Footer()
        }
    }
}

@Composable
private fun ProfileSection(
    userName: String,
    userRole: String,
    userProfileImage: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // صورة الملف الشخصي
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (userProfileImage != null) {
                // سيتم استخدام Coil أو Glide هنا لاحقاً
                Text("IMG", color = Color.White)
            } else {
                Text(
                    text = userName.split(" ").joinToString("") { it.first().toString() }.uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // الاسم والدور
        Column {
            Text(
                text = userName,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Badge(
                containerColor = Color.White.copy(alpha = 0.2f),
                contentColor = Color.White
            ) {
                Text(
                    text = userRole,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun MainNavigation(
    activeTab: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        MenuItem("Home", "الرئيسية", Icons.Default.Home),
        MenuItem("Dashboard", "لوحة المهام", Icons.Default.Dashboard),
        MenuItem("Courses", "الكورسات", Icons.Default.School),
        MenuItem("Library", "المكتبة", Icons.Default.MenuBook),
        MenuItem("Messages", "الرسائل", Icons.Default.Message, badge = 3),
    )
    
    items.forEach { item ->
        SideMenuItem(
            item = item,
            isActive = activeTab == item.id,
            onClick = { onNavigate(item.id) }
        )
    }
}

@Composable
private fun CampusServices(
    activeTab: String,
    onNavigate: (String) -> Unit
) {
    // عنوان القسم
    Text(
        text = "خدمات الحرم الجامعي",
        color = Color.White.copy(alpha = 0.8f),
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
    )
    
    val items = listOf(
        MenuItem("Clubs", "الأندية", Icons.Default.Groups),
        MenuItem("News", "الأخبار", Icons.Default.Newspaper),
        MenuItem("Events", "الفعاليات", Icons.Default.Event),
        MenuItem("CampusMap", "خريطة الحرم", Icons.Default.Map),
        MenuItem("Achievements", "الإنجازات", Icons.Default.EmojiEvents),
        MenuItem("CareerCenter", "مركز التوظيف", Icons.Default.Work),
        MenuItem("UniversityMarket", "سوق الجامعة", Icons.Default.Store),
    )
    
    items.forEach { item ->
        SideMenuItem(
            item = item,
            isActive = activeTab == item.id,
            onClick = { onNavigate(item.id) }
        )
    }
}

@Composable
private fun SystemMenu(
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        MenuItem("Settings", "الإعدادات", Icons.Default.Settings),
        MenuItem("Help", "المساعدة والدعم", Icons.Default.HelpOutline),
        MenuItem("Saved", "المحفوظات", Icons.Default.BookmarkBorder),
        MenuItem("Logout", "تسجيل الخروج", Icons.Default.Logout),
    )
    
    items.forEach { item ->
        SideMenuItem(
            item = item,
            isActive = false,
            onClick = { onNavigate(item.id) },
            isLogout = item.id == "Logout"
        )
    }
}

@Composable
private fun SideMenuItem(
    item: MenuItem,
    isActive: Boolean,
    onClick: () -> Unit,
    isLogout: Boolean = false
) {
    var isPressed by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .background(
                color = if (isActive) {
                    PrimaryBlue.copy(alpha = 0.3f)
                } else if (isPressed) {
                    Color.White.copy(alpha = 0.1f)
                } else {
                    Color.Transparent
                },
                shape = MaterialTheme.shapes.medium
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null // إزالة تأثير ripple
            ) {
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // الأيقونة
            Icon(
                imageVector = item.icon as androidx.compose.ui.graphics.vector.ImageVector,
                contentDescription = item.label,
                tint = if (isActive) PrimaryBlue else Color.White,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // النص
            Text(
                text = item.label,
                color = if (isActive) PrimaryBlue else Color.White,
                fontSize = 15.sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            
            // Badge
            if (item.badge != null) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White
                ) {
                    Text(
                        text = item.badge.toString(),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Footer() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.1f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Al-Nahrain Campus v1.0",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "© 2025 All rights reserved",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )
    }
}

// أيقونات Material الافتراضية
object Icons {
    object Default {
        val Home = androidx.compose.material.icons.filled.Home
        val Dashboard = androidx.compose.material.icons.filled.Dashboard
        val School = androidx.compose.material.icons.filled.School
        val MenuBook = androidx.compose.material.icons.filled.MenuBook
        val Message = androidx.compose.material.icons.filled.Message
        val Groups = androidx.compose.material.icons.filled.Groups
        val Newspaper = androidx.compose.material.icons.filled.Newspaper
        val Event = androidx.compose.material.icons.filled.Event
        val Map = androidx.compose.material.icons.filled.Map
        val EmojiEvents = androidx.compose.material.icons.filled.EmojiEvents
        val Work = androidx.compose.material.icons.filled.Work
        val Store = androidx.compose.material.icons.filled.Store
        val Settings = androidx.compose.material.icons.filled.Settings
        val HelpOutline = androidx.compose.material.icons.filled.HelpOutline
        val BookmarkBorder = androidx.compose.material.icons.filled.BookmarkBorder
        val Logout = androidx.compose.material.icons.filled.Logout
    }
}
