package com.alnahrain.campus.domain.model.academic

/**
 * مخرجات التعلم للمقرر (Course Learning Outcomes - CLOs)
 * وفق نظام التعليم القائم على المخرجات (OBE)
 * 
 * @property id المعرف الفريد
 * @property courseId معرف المقرر التابع له
 * @property code رمز مخرج التعلم (مثال: CLO1, CLO2)
 * @property descriptionAr الوصف بالعربية
 * @property descriptionEn الوصف بالإنجليزية
 * @property domain مجال بلوم (معرفي، مهاراتي، وجداني)
 * @property level مستوى بلوم (تذكر، فهم، تطبيق، تحليل، تركيب، تقويم)
 */
data class LearningOutcome(
    val id: String,
    val courseId: String,
    val code: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val domain: BloomDomain,
    val level: BloomLevel
) {
    enum class BloomDomain {
        COGNITIVE,      // معرفي
        PSYCHOMOTOR,    // مهاراتي
        AFFECTIVE       // وجداني
    }
    
    enum class BloomLevel(val order: Int) {
        REMEMBER(1),    // تذكر
        UNDERSTAND(2),  // فهم
        APPLY(3),       // تطبيق
        ANALYZE(4),     // تحليل
        EVALUATE(5),    // تقويم
        CREATE(6)       // ابتكار
    }
}

/**
 * تقييم مرتبط بمخرج تعلم محدد
 */
data class AssessmentAlignment(
    val assessmentId: String,
    val learningOutcomeId: String,
    val weight: Double, // نسبة المساهمة في تحقيق مخرج التعلم
    val achievedScore: Double? = null // الدرجة المحققة
) {
    fun isAchieved(minimumScore: Double = 50.0): Boolean {
        return achievedScore != null && achievedScore >= minimumScore
    }
}
