package com.campus.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.campus.app.ui.theme.CampusTheme
import com.campus.app.data.models.*

/**
 * داشبورد الطالب الرئيسي - الواجهة الأكاديمية الشاملة
 * تجمع بين النظام العراقي (HEPIQ, بولونيا) والتجربة العالمية
 */
@Composable
fun StudentDashboard(
    student: Student = Student.mock(),
    onNavigateToCourse: (String) -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {}
) {
    val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greeting = when {
        currentHour < 12 -> "صباح الخير"
        currentHour < 18 -> "مساء الخير"
        else -> "مساء النور"
    }

    Scaffold(
        topBar = {
            DashboardTopBar(
                studentName = student.fullName,
                universityName = student.universityName,
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ترحيب وحالة الطالب
            item {
                WelcomeSection(
                    greeting = greeting,
                    studentName = student.fullName,
                    currentStage = student.academicStage,
                    gpa = student.gpa,
                    attendanceRate = student.attendanceRate
                )
            }

            // إحصائيات سريعة (بولونيا)
            item {
                QuickStatsRow(
                    ectsCredits = student.totalEctsCredits,
                    completedCourses = student.completedCoursesCount,
                    pendingAssignments = student.pendingAssignmentsCount,
                    nextExamDays = student.daysUntilNextExam
                )
            }

            // تنبيهات ذكية (Early Warning System)
            if (student.atRiskSubjects.isNotEmpty()) {
                item {
                    EarlyWarningSection(
                        atRiskSubjects = student.atRiskSubjects,
                        onDismiss = {}
                    )
                }
            }

            // الجدول اليومي
            item {
                TodayScheduleSection(
                    schedule = student.todaySchedule,
                    onCourseClick = onNavigateToCourse
                )
            }

            // المقررات الدراسية
            item {
                Text(
                    text = "مقرراتي",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            
            items(student.courses.take(5)) { course ->
                CourseCard(
                    course = course,
                    onClick = { onNavigateToCourse(course.id) }
                )
            }

            // إنجازات حديثة
            item {
                Text(
                    text = "إنجازات حديثة",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            
            items(student.recentAchievements) { achievement ->
                AchievementCard(achievement = achievement)
            }

            // مساحة سفلية
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

/**
 * الشريط العلوي للداشبورد
 */
@Composable
private fun DashboardTopBar(
    studentName: String,
    universityName: String,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = universityName,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Campus",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Person,
                            contentDescription = "الملف الشخصي",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    IconButton(onClick = onNotificationClick) {
                        Box {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Notifications,
                                contentDescription = "الإشعارات",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            // Badge للإشعارات غير المقروءة
                            Surface(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd),
                                shape = RoundedCornerShape(50),
                                color = Color.Red
                            ) {}
                        }
                    }
                }
            }
        }
    }
}

/**
 * قسم الترحيب والإحصائيات الشخصية
 */
@Composable
private fun WelcomeSection(
    greeting: String,
    studentName: String,
    currentStage: Int,
    gpa: Double,
    attendanceRate: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$greeting، $studentName 👋",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    label = "المرحلة",
                    value = "$currentStage",
                    icon = "🎓"
                )
                StatItem(
                    label = "المعدل",
                    value = String.format("%.2f", gpa),
                    icon = "📊"
                )
                StatItem(
                    label = "الحضور",
                    value = "${attendanceRate.toInt()}%",
                    icon = "✅"
                )
            }
        }
    }
}

/**
 * عنصر إحصائية صغيرة
 */
@Composable
private fun StatItem(
    label: String,
    value: String,
    icon: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 24.sp
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * صف الإحصائيات السريعة (نظام بولونيا)
 */
@Composable
private fun QuickStatsRow(
    ectsCredits: Int,
    completedCourses: Int,
    pendingAssignments: Int,
    nextExamDays: Int
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        item {
            StatCard(
                title = "وحدات ECTS",
                value = "$ectsCredits",
                subtitle = "من 240 وحدة",
                color = Color(0xFF243AF2)
            )
        }
        
        item {
            StatCard(
                title = "المقررات",
                value = "$completedCourses",
                subtitle = "مكتملة",
                color = Color(0xFF16A34A)
            )
        }
        
        item {
            StatCard(
                title = "الواجبات",
                value = "$pendingAssignments",
                subtitle = "قيد الانتظار",
                color = Color(0xFFF59E0B)
            )
        }
        
        item {
            StatCard(
                title = "الامتحان",
                value = "$nextExamDays",
                subtitle = "يوم متبقي",
                color = Color(0xFFEF4444)
            )
        }
    }
}

/**
 * بطاقة إحصائية
 */
@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color
) {
    Card(
        modifier = Modifier.width(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = color,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = color.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * قسم الإنذار المبكر للطلاب المتعثرين
 */
@Composable
private fun EarlyWarningSection(
    atRiskSubjects: List<AtRiskSubject>,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFEF2F2)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚠️ انتبه! مواد تحتاج دعم",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFDC2626)
                )
                TextButton(onClick = onDismiss) {
                    Text("✕")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            atRiskSubjects.forEach { subject ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = subject.subjectName,
                        fontSize = 14.sp,
                        color = Color(0xFF7F1D1D)
                    )
                    Text(
                        text = "${subject.currentGrade}% • خطر: ${subject.riskLevel}",
                        fontSize = 12.sp,
                        color = Color(0xFF991B1B)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "💡 نوصي بمراجعة المواد الإضافية وجدولة جلسات مع المرشد الأكاديمي",
                fontSize = 12.sp,
                color = Color(0xFF991B1B),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

/**
 * قسم جدول اليوم
 */
@Composable
private fun TodayScheduleSection(
    schedule: List<ScheduleItem>,
    onCourseClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "جدول اليوم",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = {}) {
                Text("عرض الكل")
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        schedule.forEach { item ->
            ScheduleCard(
                item = item,
                onClick = { onCourseClick(item.courseId) }
            )
        }
    }
}

/**
 * بطاقة محاضرة من الجدول
 */
@Composable
private fun ScheduleCard(
    item: ScheduleItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isLive) 
                Color(0xFFFEE2E2) 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.isLive) {
                        Surface(
                            color = Color(0xFFEF4444),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = item.courseName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "🕐 ${item.startTime} - ${item.endTime}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "📍 ${item.location}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
                    contentDescription = "الدخول"
                )
            }
        }
    }
}

/**
 * بطاقة المقرر الدراسي
 */
@Composable
private fun CourseCard(
    course: Course,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = course.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📚 ${course.ectsCredits} ECTS",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "⏱ ${course.totalWorkloadHours} ساعة",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // شريط التقدم
                LinearProgressIndicator(
                    progress = course.progress / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "${course.progress}% مكتمل",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
                contentDescription = "الدخول",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * بطاقة الإنجاز
 */
@Composable
private fun AchievementCard(
    achievement: Achievement
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = achievement.badgeColor.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = achievement.icon,
                fontSize = 32.sp
            )
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = achievement.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = achievement.badgeColor
                )
                Text(
                    text = achievement.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = achievement.date,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// بيانات تجريبية
data class AtRiskSubject(
    val subjectName: String,
    val currentGrade: Double,
    val riskLevel: String
)

data class ScheduleItem(
    val courseId: String,
    val courseName: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val isLive: Boolean = false
)

data class Achievement(
    val icon: String,
    val title: String,
    val description: String,
    val date: String,
    val badgeColor: Color
)
