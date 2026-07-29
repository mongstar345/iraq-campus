package com.campus.app.ui.learning.player

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.app.domain.model.Lecture
import com.campus.app.domain.model.LectureCheckpoint

/**
 * مشغل المحاضرات الذكي - Smart Lecture Player
 * يدمج بين الفيديو، التلخيص بالذكاء الاصطناعي، والترجمة الفورية
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartLecturePlayer(
    lecture: Lecture,
    onCheckpointCompleted: (String) -> Unit,
    onBack: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var showSummary by remember { mutableStateOf(true) }
    var currentSubtitle by remember { mutableStateOf("") }
    var playbackSpeed by remember { mutableStateOf(1f) }
    
    // حالة السؤال التفاعلي
    var activeCheckpoint by remember { mutableStateOf<LectureCheckpoint?>(null) }
    var showCheckpointDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lecture.title, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "عودة")
                    }
                },
                actions = {
                    // زر السرعة الذكية
                    IconButton(onClick = { 
                        playbackSpeed = if(playbackSpeed >= 2.0f) 1f else playbackSpeed + 0.25f 
                    }) {
                        Text("${playbackSpeed}x", fontWeight = FontWeight.Bold)
                    }
                    // زر الملخص الجانبي
                    IconButton(onClick = { showSummary = !showSummary }) {
                        Icon(
                            if(showSummary) Icons.Default.ViewSidebar else Icons.Default.ViewSidebarOff,
                            contentDescription = "الملخص"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // منطقة الفيديو الرئيسية
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color.Black),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // محاكاة لمشغل الفيديو
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Video Player Content", color = Color.White)
                    
                    // أزرار التحكم
                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        IconButton(onClick = { isPlaying = !isPlaying }) {
                            Icon(
                                if(isPlaying) Icons.Default.Pause else Icons.Default.Play,
                                contentDescription = "تشغيل",
                                tint = Color.White
                            )
                        }
                    }
                    
                    // الترجمة الفورية العائمة
                    if(currentSubtitle.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = currentSubtitle,
                                color = Color.White,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // شريط التقدم التفاعلي
                LinearProgressIndicator(
                    progress = 0.45f, // مثال
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                
                // نقاط التوقف التفاعلية (Checkpoints)
                if(lecture.checkpoints.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(lecture.checkpoints) { checkpoint ->
                            CheckpointItem(
                                checkpoint = checkpoint,
                                onClick = { 
                                    activeCheckpoint = checkpoint
                                    showCheckpointDialog = true 
                                }
                            )
                        }
                    }
                }
            }

            // اللوحة الجانبية للتلخيص الذكي (AI Summary)
            AnimatedVisibility(
                visible = showSummary,
                enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
                modifier = Modifier.width(350.dp).fillMaxHeight()
            ) {
                AISummaryPanel(
                    lectureId = lecture.id,
                    onClose = { showSummary = false }
                )
            }
        }
    }

    // نافذة السؤال التفاعلي
    if(showCheckpointDialog && activeCheckpoint != null) {
        InteractiveCheckpointDialog(
            checkpoint = activeCheckpoint!!,
            onDismiss = { showCheckpointDialog = false },
            onSubmit = { correct ->
                if(correct) onCheckpointCompleted(lecture.id)
                showCheckpointDialog = false
            }
        )
    }
}

@Composable
private fun CheckpointItem(
    checkpoint: LectureCheckpoint,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if(checkpoint.isCompleted) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if(checkpoint.isCompleted) Icons.Default.CheckCircle else Icons.Default.HelpOutline,
                contentDescription = null,
                tint = if(checkpoint.isCompleted) MaterialTheme.colorScheme.primary else Color.Gray
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("سؤال تفاعلي", fontSize = 12.sp, color = Color.Gray)
                Text(checkpoint.questionPreview, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun AISummaryPanel(
    lectureId: String,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ملخص الذكاء الاصطناعي", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "إغلاق")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // محاكاة لمحتوى الملخص
        LazyColumn {
            item {
                Text("النقاط الرئيسية:", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                listOf(
                    "مقدمة في ميكانيكا الكم وتطبيقاتها الحديثة",
                    "شرح معادلة شرودنغر ودوال الموجة",
                    "تجربة الشق المزدوج وأهميتها التاريخية"
                ).forEach { point ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = MaterialTheme.colorScheme.primary)
                        Text(point, modifier = Modifier.padding(bottom = 8.dp))
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("المصطلحات العلمية:", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                ChipRow()
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { /* توليد أسئلة مراجعة */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إنشاء اختبار مراجعة")
                }
            }
        }
    }
}

@Composable
private fun ChipRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Quantum Entanglement", "Wave Function", "Superposition").forEach { term ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(term, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun InteractiveCheckpointDialog(
    checkpoint: LectureCheckpoint,
    onDismiss: () -> Unit,
    onSubmit: (Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("سؤال تفاعلي") },
        text = {
            Column {
                Text(checkpoint.fullQuestion)
                Spacer(modifier = Modifier.height(16.dp))
                checkpoint.options.forEach { option ->
                    OutlinedButton(
                        onClick = { onSubmit(option.isCorrect) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(option.text)
                    }
                }
            }
        },
        confirmButton = { }
    )
}
