package com.alnahrain.campus.domain.model.academic

/**
 * نموذج المقرر الدراسي وفق نظام بولونيا العراقي
 * 
 * @property id المعرف الفريد للمقرر
 * @property hepiqCourseId المعرف الموحد في منظومة HEPIQ
 * @property code رمز المقرر (مثال: CS301)
 * @property nameAr الاسم بالعربية
 * @property nameEn الاسم بالإنجليزية
 * @property ectsCredits عدد وحدات ECTS (3-8 عادة)
 * @property totalWorkloadHours إجمالي الساعات الدراسية (ECTS × 25-30)
 * @property structuredHours الساعات المجدولة أسبوعياً (محاضرة + مختبر)
 * @property unstructuredHours الساعات المستقلة أسبوعياً (دراسة ذاتية)
 * @property academicStage المرحلة الدراسية (1-5)
 * @property semester الفصل الدراسي (1-10)
 * @property departmentId معرف القسم التابع له
 */
data class Course(
    val id: String,
    val hepiqCourseId: String,
    val code: String,
    val nameAr: String,
    val nameEn: String,
    val ectsCredits: Int,
    val totalWorkloadHours: Int,
    val structuredHours: Int,
    val unstructuredHours: Int,
    val academicStage: Int,
    val semester: Int,
    val departmentId: String,
    val learningOutcomes: List<LearningOutcome> = emptyList(),
    val assessments: List<Assessment> = emptyList()
) {
    // التحقق من صحة بيانات بولونيا
    fun isValidBolognaCourse(): Boolean {
        return ectsCredits in 3..8 &&
                totalWorkloadHours >= ectsCredits * 25 &&
                totalWorkloadHours <= ectsCredits * 30 &&
                structuredHours > 0 &&
                unstructuredHours > 0 &&
                academicStage in 1..5 &&
                semester in 1..10
    }
    
    // حساب نسبة الساعات المستقلة
    fun getSelfStudyPercentage(): Double {
        return (unstructuredHours.toDouble() / totalWorkloadHours) * 100
    }
}
