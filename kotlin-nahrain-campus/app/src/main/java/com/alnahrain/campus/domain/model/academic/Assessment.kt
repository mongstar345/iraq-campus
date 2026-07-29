package com.alnahrain.campus.domain.model.academic

import java.time.LocalDateTime

/**
 * نموذج التقييم وفق نظام بولونيا
 * 
 * @property id المعرف الفريد
 * @property courseId معرف المقرر
 * @property title عنوان التقييم
 * @property descriptionAr الوصف بالعربية
 * @property descriptionEn الوصف بالإنجليزية
 * @property category فئة التقييم (كويز، واجب، مختبر، تقرير، امتحان نصفي، نهائي)
 * @property evaluationType نوع التقييم (سعي مستمر formative أو امتحان نهائي summative)
 * @property maxScore الدرجة العظمى
 * @property weightPercentage الوزن النسبي من الدرجة الكلية
 * @property estimatedSelfStudyHours الساعات المستقلة المقدرة لإنجاز التقييم
 * @property dueDate موعد التسليم النهائي
 */
data class Assessment(
    val id: String,
    val courseId: String,
    val title: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val category: AssessmentCategory,
    val evaluationType: EvaluationType,
    val maxScore: Double,
    val weightPercentage: Double,
    val estimatedSelfStudyHours: Int,
    val dueDate: LocalDateTime? = null,
    val alignedOutcomes: List<String> = emptyList() // معرفات مخرجات التعلم المرتبطة
) {
    enum class AssessmentCategory {
        QUIZ,           // كويز
        ASSIGNMENT,     // واجب
        PRACTICAL_LAB,  // مختبر عملي
        REPORT,         // تقرير
        MIDTERM_EXAM,   // امتحان نصفي
        FINAL_EXAM      // امتحان نهائي
    }
    
    enum class EvaluationType {
        FORMATIVE,  // سعي مستمر (40-50% من الدرجة الكلية)
        SUMMATIVE   // امتحان نهائي (50-60% من الدرجة الكلية)
    }
    
    // التحقق من أن الوزن النسبي ضمن حدود بولونيا
    fun isValidBolognaAssessment(): Boolean {
        return when (evaluationType) {
            EvaluationType.FORMATIVE -> weightPercentage in 40.0..50.0
            EvaluationType.SUMMATIVE -> weightPercentage in 50.0..60.0
        }
    }
}

/**
 * تسليم الطالب للتقييم
 */
data class StudentSubmission(
    val id: String,
    val assessmentId: String,
    val studentId: String,
    val content: String? = null,
    val fileUrl: String? = null,
    val submittedAt: LocalDateTime,
    val obtainedScore: Double? = null,
    val feedback: String? = null,
    val gradedBy: String? = null,
    val gradedAt: LocalDateTime? = null,
    val trackedTimeSpentMinutes: Int = 0, // الوقت الفعلي المنقضي على المنصة
    val isLate: Boolean = false
) {
    fun isGraded(): Boolean = obtainedScore != null
    
    fun getPercentage(): Double? {
        return obtainedScore?.let { score ->
            val maxScore = assessments.find { it.id == assessmentId }?.maxScore ?: return null
            (score / maxScore) * 100
        }
    }
    
    companion object {
        private val assessments = mutableListOf<Assessment>()
        
        fun registerAssessment(assessment: Assessment) {
            assessments.add(assessment)
        }
    }
}

/**
 * سجل مزامنة الدرجات مع HEPIQ
 */
data class GradeSyncRecord(
    val id: String,
    val studentId: String,
    val courseId: String,
    val sectionId: String,
    val formativeScore: Double, // مجموع درجات السعي المستمر
    val summativeScore: Double, // درجة الامتحان النهائي
    val finalScore: Double,     // الدرجة الكلية (من 100)
    val ectsGrade: ECTSGrade,   // التقدير الأوروبي
    val syncStatus: SyncStatus,
    val attempts: Int = 0,
    val lastAttemptAt: LocalDateTime? = null,
    val errorMessage: String? = null
) {
    enum class SyncStatus {
        PENDING,      // بانتظار المزامنة
        PROCESSING,   // قيد المعالجة
        SYNCED,       // تمت المزامنة بنجاح
        FAILED        // فشلت المزامنة
    }
    
    enum class ECTSGrade(val minScore: Double, val displayName: String) {
        A(90.0, "ممتاز - Outstanding"),
        B(80.0, "جيد جداً - Above Average"),
        C(70.0, "جيد - Average"),
        D(60.0, "مقبول - Satisfactory"),
        E(50.0, "كافٍ - Pass"),
        FX(0.0, "راسب - Fail");
        
        companion object {
            fun fromScore(score: Double): ECTSGrade {
                return values().firstOrNull { grade ->
                    score >= grade.minScore
                } ?: FX
            }
        }
    }
}
