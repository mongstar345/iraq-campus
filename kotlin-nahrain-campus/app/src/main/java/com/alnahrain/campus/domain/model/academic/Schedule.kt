package com.alnahrain.campus.domain.model.academic

import java.time.DayOfWeek
import java.time.LocalTime

/**
 * نموذج الشعبة الدراسية (Section)
 */
data class CourseSection(
    val id: String,
    val hepiqSectionId: String,
    val courseId: String,
    val instructorId: String,
    val sectionName: String, // A, B, C...
    val academicYear: String, // 2025-2026
    val maxCapacity: Int = 50,
    val enrolledCount: Int = 0,
    val schedule: List<ClassSchedule> = emptyList()
) {
    fun isAvailable(): Boolean = enrolledCount < maxCapacity
    
    fun getAvailabilityPercentage(): Double {
        return ((maxCapacity - enrolledCount).toDouble() / maxCapacity) * 100
    }
}

/**
 * جدول المحاضرات الأسبوعي
 */
data class ClassSchedule(
    val id: String,
    val sectionId: String,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val location: String, // رقم القاعة أو المختبر
    val type: ClassType,
    val isOnline: Boolean = false,
    val onlineLink: String? = null
) {
    enum class ClassType {
        LECTURE,      // محاضرة نظرية
        TUTORIAL,     // جلسة تطبيقية
        LAB,          // مختبر عملي
        SEMINAR       // ندوة
    }
    
    fun durationInMinutes(): Int {
        return java.time.Duration.between(startTime, endTime).toMinutes().toInt()
    }
    
    fun overlapsWith(other: ClassSchedule): Boolean {
        if (this.dayOfWeek != other.dayOfWeek) return false
        
        return !(this.endTime <= other.startTime || this.startTime >= other.endTime)
    }
}

/**
 * سجل الحضور والغياب
 */
data class AttendanceRecord(
    val id: String,
    val scheduleId: String,
    val studentId: String,
    val date: java.time.LocalDate,
    val status: AttendanceStatus,
    val checkInTime: java.time.LocalDateTime? = null,
    val checkOutTime: java.time.LocalDateTime? = null,
    val method: CheckInMethod,
    val notes: String? = null
) {
    enum class AttendanceStatus {
        PRESENT,      // حاضر
        ABSENT,       // غائب
        EXCUSED,      // بعذر مقبول
        LATE          // متأخر
    }
    
    enum class CheckInMethod {
        QR_CODE,      // مسح رمز QR
        GEOFENCE,     // التحقق من الموقع
        MANUAL,       // تسجيل يدوي
        ONLINE        // حضور إلكتروني
    }
    
    fun isAbsentOrLate(): Boolean = status == AttendanceStatus.ABSENT || status == AttendanceStatus.LATE
}

/**
 * إحصائيات الحضور للطالب في مقرر معين
 */
data class AttendanceStatistics(
    val studentId: String,
    val courseId: String,
    val totalSessions: Int,
    val presentCount: Int,
    val absentCount: Int,
    val excusedCount: Int,
    val lateCount: Int,
    val attendancePercentage: Double
) {
    fun isAtRisk(threshold: Double = 75.0): Boolean {
        return attendancePercentage < threshold
    }
    
    fun getWarningLevel(): WarningLevel {
        return when {
            attendancePercentage >= 90.0 -> WarningLevel.NONE
            attendancePercentage >= 80.0 -> WarningLevel.LOW
            attendancePercentage >= 75.0 -> WarningLevel.MEDIUM
            else -> WarningLevel.HIGH
        }
    }
    
    enum class WarningLevel {
        NONE,     // لا يوجد تحذير
        LOW,      // تحذير بسيط
        MEDIUM,   // تحذير متوسط
        HIGH      // خطر الحرمان
    }
}
