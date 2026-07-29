package com.campus.app.data.models

import androidx.compose.ui.graphics.Color

/**
 * نموذج الطالب الجامعي العراقي
 * متوافق مع منظومة HEPIQ ومسار بولونيا
 */
data class Student(
    val id: String,
    val hepiqUserId: String, // المعرف الموحد من HEPIQ
    val fullName: String,
    val email: String,
    val universityName: String,
    val collegeName: String,
    val departmentName: String,
    val academicStage: Int, // 1-5
    val semester: Int, // 1-10
    val gpa: Double, // المعدل التراكمي
    val attendanceRate: Double, // نسبة الحضور
    val totalEctsCredits: Int, // مجموع وحدات ECTS المكتسبة
    val completedCoursesCount: Int,
    val pendingAssignmentsCount: Int,
    val daysUntilNextExam: Int,
    val atRiskSubjects: List<AtRiskSubject>, // مواد الخطر (Early Warning)
    val todaySchedule: List<ScheduleItem>,
    val courses: List<Course>,
    val recentAchievements: List<Achievement>
) {
    companion object {
        fun mock(): Student {
            return Student(
                id = "1",
                hepiqUserId = "HEPIQ-2026-STU-5001",
                fullName = "أحمد حيدر علاوي الساعدي",
                email = "ahmed.phys2026@uobaghdad.edu.iq",
                universityName = "Al-Nahrain",
                collegeName = "كلية العلوم",
                departmentName = "قسم الفيزياء",
                academicStage = 3,
                semester = 5,
                gpa = 3.75,
                attendanceRate = 92.5,
                totalEctsCredits = 98,
                completedCoursesCount = 18,
                pendingAssignmentsCount = 5,
                daysUntilNextExam = 12,
                atRiskSubjects = listOf(
                    AtRiskSubject("ميكانيك كمي", 45.0, "مرتفع"),
                    AtRiskSubject("فيزياء حديثة", 48.0, "متوسط")
                ),
                todaySchedule = listOf(
                    ScheduleItem(
                        courseId = "PHYS302",
                        courseName = "ميكانيك كمي",
                        startTime = "09:00",
                        endTime = "11:00",
                        location = "قاعة A1 - كلية العلوم",
                        isLive = true
                    ),
                    ScheduleItem(
                        courseId = "MATH301",
                        courseName = "رياضيات متقدمة",
                        startTime = "12:00",
                        endTime = "14:00",
                        location = "قاعة B3 - كلية العلوم",
                        isLive = false
                    )
                ),
                courses = listOf(
                    Course(
                        id = "PHYS302",
                        hepiqCourseId = "CRS-PHYS302",
                        name = "ميكانيك كمي",
                        code = "PHYS302",
                        ectsCredits = 6,
                        totalWorkloadHours = 150,
                        structuredHoursPerWeek = 4,
                        unstructuredHoursPerWeek = 6,
                        progress = 65,
                        instructorName = "د. مصطفى جواد التميمي"
                    ),
                    Course(
                        id = "MATH301",
                        hepiqCourseId = "CRS-MATH301",
                        name = "رياضيات متقدمة",
                        code = "MATH301",
                        ectsCredits = 5,
                        totalWorkloadHours = 125,
                        structuredHoursPerWeek = 3,
                        unstructuredHoursPerWeek = 5,
                        progress = 78,
                        instructorName = "د. سارة أحمد"
                    ),
                    Course(
                        id = "CS301",
                        hepiqCourseId = "CRS-CS301",
                        name = "برمجة متقدمة",
                        code = "CS301",
                        ectsCredits = 4,
                        totalWorkloadHours = 100,
                        structuredHoursPerWeek = 3,
                        unstructuredHoursPerWeek = 4,
                        progress = 82,
                        instructorName = "م. علي حسين"
                    )
                ),
                recentAchievements = listOf(
                    Achievement(
                        icon = "🏆",
                        title = "الأعلى في الكويز",
                        description = "حصلت على الدرجة الكاملة في كويز ميكانيك كمي",
                        date = "2026-07-28",
                        badgeColor = Color(0xFFF59E0B)
                    ),
                    Achievement(
                        icon = "📚",
                        title = "مثابر",
                        description = "أكملت 10 ساعات دراسة ذاتية هذا الأسبوع",
                        date = "2026-07-27",
                        badgeColor = Color(0xFF16A34A)
                    ),
                    Achievement(
                        icon = "⚡",
                        title = "حضور مثالي",
                        description = "حضرت جميع المحاضرات لشهر يوليو",
                        date = "2026-07-26",
                        badgeColor = Color(0xFF243AF2)
                    )
                )
            )
        }
    }
}

/**
 * نموذج المادة المعرضة للخطر (Early Warning System)
 */
data class AtRiskSubject(
    val subjectName: String,
    val currentGrade: Double,
    val riskLevel: String // منخفض، متوسط، مرتفع
)

/**
 * نموذج جدول المحاضرات
 */
data class ScheduleItem(
    val courseId: String,
    val courseName: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val isLive: Boolean = false
)

/**
 * نموذج المقرر الدراسي وفق بولونيا
 */
data class Course(
    val id: String,
    val hepiqCourseId: String,
    val name: String,
    val code: String,
    val ectsCredits: Int,
    val totalWorkloadHours: Int,
    val structuredHoursPerWeek: Int,
    val unstructuredHoursPerWeek: Int,
    val progress: Int, // نسبة الإنجاز
    val instructorName: String
)

/**
 * نموذج الإنجاز والشارة
 */
data class Achievement(
    val icon: String,
    val title: String,
    val description: String,
    val date: String,
    val badgeColor: Color
)
