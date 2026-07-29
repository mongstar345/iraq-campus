package com.campus.app.domain.model

/**
 * نموذج المحاضرة الذكية المتوافقة مع بولونيا
 * تدعم الفيديو، الترجمة، والأسئلة التفاعلية
 */
data class Lecture(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val videoUrl: String,
    val durationSeconds: Int,
    val weekNumber: Int,
    val isLive: Boolean = false,
    val checkpoints: List<LectureCheckpoint> = emptyList(),
    val aiSummaryAvailable: Boolean = true,
    val translationLanguages: List<String> = listOf("ar", "en"),
    val attachments: List<Attachment> = emptyList()
)

data class Attachment(
    val id: String,
    val name: String,
    val type: String, // PDF, PPT, DOC
    val url: String,
    val sizeBytes: Long
)

/**
 * نقطة توقف تفاعلية داخل المحاضرة
 * تظهر سؤالاً للطالب للتأكد من الفهم
 */
data class LectureCheckpoint(
    val id: String,
    val lectureId: String,
    val timestampSeconds: Int, // متى يظهر السؤال
    val questionPreview: String, // نص مختصر
    val fullQuestion: String,
    val options: List<CheckpointOption>,
    val isCompleted: Boolean = false,
    val pointsAwarded: Int = 10
)

data class CheckpointOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean
)
