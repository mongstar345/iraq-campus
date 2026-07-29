package com.campus.student.ui.screens.ta_dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.student.ui.theme.PrimaryBlue
import java.time.LocalDate
import java.time.LocalTime

// نماذج البيانات
data class TALabSession(
    val id: String,
    val courseName: String,
    val stage: String,
    val time: LocalTime,
    val location: String,
    val studentsCount: Int,
    val status: LabStatus
)

enum class LabStatus { UPCOMING, ONGOING, COMPLETED, ISSUES }

data class TATask(
    val id: String,
    val title: String,
    val assignedBy: String,
    val deadline: LocalDate,
    val priority: TaskPriority,
    val isCompleted: Boolean,
    val description: String
)

enum class TaskPriority { LOW, MEDIUM, HIGH, URGENT }

data class TAPermission(
    val id: String,
    val name: String,
    val isEnabled: Boolean,
    val category: PermissionCategory
)

enum class PermissionCategory { ATTENDANCE, GRADING, COMMUNICATION, LAB_MANAGEMENT, REPORTS }

@Composable
fun TADashboardScreen(
    onNavigateToLab: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    // بيانات تجريبية (ستأتي من ViewModel في التطبيق الفعلي)
    val todaySessions = remember {
        listOf(
            TALabSession("1", "فيزياء عامة", "الأولى", LocalTime.of(9, 0), "مختبر 1", 25, LabStatus.ONGOING),
            TALabSession("2", "كيمياء عضوية", "الثانية", LocalTime.of(11, 0), "مختبر 3", 20, LabStatus.UPCOMING),
            TALabSession("3", "أحياء دقيقة", "الثالثة", LocalTime.of(13, 0), "مختبر 2", 18, LabStatus.ISSUES)
        )
    }

    val pendingTasks = remember {
        listOf(
            TATask("1", "تصحيح تقارير المختبر", "د. أحمد علي", LocalDate.now().plusDays(2), TaskPriority.HIGH, false, "تصحيح تقارير تجربة رقم 3"),
            TATask("2", "تحضير تجربة الأسبوع القادم", "د. أحمد علي", LocalDate.now().plusDays(4), TaskPriority.MEDIUM, false, "تجهيز المحاليل والأجهزة"),
            TATask("3", "رفع درجات الكويز", "د. سارة محمود", LocalDate.now(), TaskPriority.URGENT, true, "رفع درجات كويز الفصل الأول")
        )
    }

    val permissions = remember {
        mutableStateListOf(
            TAPermission("1", "تسجيل الحضور", true, PermissionCategory.ATTENDANCE),
            TAPermission("2", "مراجعة الواجبات", true, PermissionCategory.GRADING),
            TAPermission("3", "الرد على استفسارات الطلبة", false, PermissionCategory.COMMUNICATION),
            TAPermission("4", "إدارة المختبرات", true, PermissionCategory.LAB_MANAGEMENT),
            TAPermission("5", "رفع التقارير", true, PermissionCategory.REPORTS)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("لوحة المعيد", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("قسم علوم الحاسوب", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = { /* فتح إعدادات الصلاحيات */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = "الإعدادات"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // ملخص اليوم
            item {
                TodaySummaryCard(
                    sessionsCount = todaySessions.count { it.status == LabStatus.ONGOING || it.status == LabStatus.UPCOMING },
                    tasksCount = pendingTasks.count { !it.isCompleted },
                    messagesCount = 5
                )
            }

            // جلسات المختبر اليوم
            item {
                Text("جلسات المختبر اليوم", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            items(todaySessions) { session ->
                LabSessionCard(session = session, onClick = onNavigateToLab)
            }

            // المهام المكلف بها
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("المهام المطلوبة", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = onNavigateToTasks) {
                        Text("عرض الكل")
                    }
                }
            }
            items(pendingTasks.take(3)) { task ->
                TaskCard(task = task)
            }

            // حالة الصلاحيات
            item {
                Text("حالة الصلاحيات المفوضة", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            item {
                PermissionsOverviewCard(permissions = permissions)
            }
        }
    }
}

@Composable
fun TodaySummaryCard(
    sessionsCount: Int,
    tasksCount: Int,
    messagesCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ملخص اليوم", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem("مختبرات اليوم", sessionsCount.toString(), androidx.compose.material.icons.Icons.Default.Science)
                SummaryItem("مهام معلقة", tasksCount.toString(), androidx.compose.material.icons.Icons.Default.TaskAlt)
                SummaryItem("رسائل جديدة", messagesCount.toString(), androidx.compose.material.icons.Icons.Default.Message)
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(24.dp)
        )
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LabSessionCard(session: TALabSession, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = when (session.status) {
                LabStatus.ONGOING -> Color(0xFFE8F5E9) // أخضر فاتح
                LabStatus.UPCOMING -> Color(0xFFE3F2FD) // أزرق فاتح
                LabStatus.ISSUES -> Color(0xFFFFEBEE) // أحمر فاتح
                LabStatus.COMPLETED -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(session.courseName, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("${session.stage} - ${session.location}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("عدد الطلبة: ${session.studentsCount}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(session.time.toString().substring(0, 5), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                StatusBadge(status = session.status)
            }
        }
    }
}

@Composable
fun StatusBadge(status: LabStatus) {
    val (text, color) = when (status) {
        LabStatus.ONGOING -> "جارية" to Color(0xFF2E7D32)
        LabStatus.UPCOMING -> "قادمة" to Color(0xFF1976D2)
        LabStatus.ISSUES -> "مشاكل" to Color(0xFFD32F2F)
        LabStatus.COMPLETED -> "مكتملة" to Color(0xFF757575)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.1f),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun TaskCard(task: TATask) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(task.title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                PriorityBadge(priority = task.priority)
            }
            Text(task.assignedBy, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "موعد التسليم: ${task.deadline}",
                    fontSize = 12.sp,
                    color = if (task.deadline.isBefore(LocalDate.now()) && !task.isCompleted) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { /* تحديث الحالة */ }
                )
            }
        }
    }
}

@Composable
fun PriorityBadge(priority: TaskPriority) {
    val (text, color) = when (priority) {
        TaskPriority.URGENT -> "عاجل" to Color(0xFFD32F2F)
        TaskPriority.HIGH -> "عالي" to Color(0xFFF57C00)
        TaskPriority.MEDIUM -> "متوسط" to Color(0xFF1976D2)
        TaskPriority.LOW -> "منخفض" to Color(0xFF388E3C)
    }
    Text(
        text = text,
        fontSize = 10.sp,
        color = color,
        modifier = Modifier.background(color.copy(alpha = 0.1f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
fun PermissionsOverviewCard(permissions: List<TAPermission>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("الصلاحيات النشطة", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            permissions.forEach { permission ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(permission.name, fontSize = 14.sp)
                    Switch(
                        checked = permission.isEnabled,
                        onCheckedChange = { /* تغيير الصلاحية - يتطلب صلاحية أستاذ */ },
                        enabled = false // المعيد لا يغير صلاحياته بنفسه
                    )
                }
            }
        }
    }
}
