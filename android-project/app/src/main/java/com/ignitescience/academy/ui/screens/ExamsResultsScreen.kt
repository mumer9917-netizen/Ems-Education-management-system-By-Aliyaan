package com.ignitescience.academy.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.curriculum.PunjabCurriculum
import com.ignitescience.academy.data.entity.ExamEntity
import com.ignitescience.academy.data.entity.ExamMarkEntity
import com.ignitescience.academy.data.entity.ExamSubjectEntity
import com.ignitescience.academy.data.entity.ExamType
import com.ignitescience.academy.data.entity.StudentEntity
import com.ignitescience.academy.data.pdf.PdfReportGenerator
import com.ignitescience.academy.ui.components.LiquidGlassAddIconButton
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassFab
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.LiquidGlassSearchBar
import com.ignitescience.academy.ui.components.LiquidGlassTabRow
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.AmberWarning
import com.ignitescience.academy.ui.theme.CrimsonDanger
import com.ignitescience.academy.ui.theme.EmeraldSuccess
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalBrandPalette
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun ExamsResultsScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    val strings = LocalStrings.current
    val emsColors = LocalEmsColors.current
    var tab by remember { mutableIntStateOf(0) }
    var filterExamType by remember { mutableStateOf<ExamType?>(null) }
    val filteredExams = remember(state.exams, filterExamType) {
        if (filterExamType == null) state.exams
        else state.exams.filter { it.examType == filterExamType }
    }
    var selectedExamId by remember(filteredExams) { mutableStateOf(filteredExams.firstOrNull()?.id) }
    var showCreateExam by remember { mutableStateOf(false) }
    var deletingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var showAddSubject by remember { mutableStateOf(false) }
    var whatsAppShareTarget by remember { mutableStateOf<Triple<ExamEntity, StudentEntity, Int>?>(null) }
    var bulkEntryMode by remember { mutableStateOf(false) }
    var bulkSelectedSubjectId by remember { mutableStateOf<Long?>(null) }
    var resultSearchQuery by remember { mutableStateOf("") }
    var resultPassFilter by remember { mutableStateOf("All") } // All, Passed, Failed
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val selectedExam = filteredExams.firstOrNull { it.id == selectedExamId } ?: filteredExams.firstOrNull()
    val subjects = remember(state.subjects, selectedExam) {
        if (selectedExam == null) emptyList() else state.subjects.filter { it.examId == selectedExam.id }
    }
    val classStudents = remember(state.students, selectedExam) {
        if (selectedExam == null) emptyList()
        else state.students.filter {
            it.className == selectedExam.className &&
                (selectedExam.section.isBlank() || it.section.equals(selectedExam.section, ignoreCase = true))
        }
    }

    val rankedResults = remember(selectedExam, subjects, classStudents, state.marks) {
        if (selectedExam == null) emptyList()
        else {
            val maxTotal = subjects.sumOf { it.totalMarks }
            classStudents.map { student ->
                val obt = subjects.sumOf { sub ->
                    state.marks.firstOrNull {
                        it.examId == selectedExam.id && it.subjectId == sub.id && it.studentId == student.id
                    }?.obtainedMarks ?: 0.0
                }
                val pct = if (maxTotal > 0) (obt / maxTotal) * 100.0 else 0.0
                Triple(student, obt, pct)
            }.sortedByDescending { it.second }
        }
    }

    val gradedResults = remember(selectedExam, rankedResults, state.marks) {
        if (selectedExam == null) emptyList()
        else rankedResults.filter { (st, _, _) ->
            state.marks.any { it.examId == selectedExam.id && it.studentId == st.id }
        }
    }
    val sharedClassAvgPct = remember(gradedResults) {
        if (gradedResults.isNotEmpty()) gradedResults.map { it.third }.average() else 0.0
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (tab == 0) {
                LiquidGlassFab(
                    onClick = { showCreateExam = true },
                    label = "Create Exam",
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 86.dp)
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LiquidGlassTabRow(
                tabs = listOf("Exams & Marks", "Result Cards", "Analytics"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )

            if (state.exams.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .padding(bottom = EmsDimens.BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Assessment,
                        message = "No examinations created yet. Tap + Create Exam to create a monthly, weekly, daily, midterm, or final exam."
                    )
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        LiquidGlassChip(
                            selected = filterExamType == null,
                            onClick = { filterExamType = null },
                            label = "All Types"
                        )
                    }
                    items(ExamType.entries) { et ->
                        LiquidGlassChip(
                            selected = filterExamType == et,
                            onClick = { filterExamType = et },
                            label = et.displayName
                        )
                    }
                }

                if (filteredExams.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .padding(bottom = EmsDimens.BottomBarSafePadding),
                        contentAlignment = Alignment.Center
                    ) {
                        LiquidGlassEmptyState(
                            icon = Icons.Rounded.Assessment,
                            message = "No ${filterExamType?.displayName ?: ""} examinations found. Tap 'All Types' or create a new exam."
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredExams, key = { it.id }) { ex ->
                            LiquidGlassChip(
                                selected = selectedExam?.id == ex.id,
                                onClick = { selectedExamId = ex.id },
                                label = "${ex.title} • ${ex.className}"
                            )
                        }
                    }

                    when (tab) {
                        0 -> if (selectedExam != null) {
                            val bulkSubject = subjects.firstOrNull { it.id == bulkSelectedSubjectId } ?: subjects.firstOrNull()
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 160.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                "${selectedExam.examType.displayName} • ${selectedExam.className}${if (selectedExam.section.isNotBlank()) " (${selectedExam.section})" else ""} • ${selectedExam.examDate}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                LiquidGlassAddIconButton(
                                                    onClick = { showAddSubject = true },
                                                    contentDescription = "Add Subject"
                                                )
                                                Text(
                                                    "Add Subject",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { showAddSubject = true }
                                                        .padding(horizontal = 4.dp, vertical = 6.dp)
                                                )
                                                Spacer(Modifier.weight(1f))
                                                LiquidGlassOutlinedButton(
                                                    text = "Class PDF",
                                                    icon = Icons.Rounded.PictureAsPdf,
                                                    minHeight = 42.dp,
                                                    onClick = { viewModel.exportExamReportPdf(selectedExam) }
                                                )
                                                LiquidGlassIconButton(
                                                    icon = Icons.Rounded.Delete,
                                                    contentDescription = "Delete Exam",
                                                    onClick = { deletingExam = selectedExam },
                                                    tint = MaterialTheme.colorScheme.error,
                                                    containerTint = MaterialTheme.colorScheme.error,
                                                    size = 42.dp,
                                                    iconSize = 18.dp
                                                )
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "Entry Mode:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                LiquidGlassChip(
                                                    selected = !bulkEntryMode,
                                                    onClick = { bulkEntryMode = false },
                                                    label = "By Student"
                                                )
                                                LiquidGlassChip(
                                                    selected = bulkEntryMode,
                                                    onClick = { bulkEntryMode = true },
                                                    label = "Bulk Class Entry"
                                                )
                                            }
                                        }
                                    }
                                }

                                if (classStudents.isEmpty()) {
                                    item {
                                        LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                                            EmptyHint("No students enrolled in ${selectedExam.className}${if (selectedExam.section.isNotBlank()) " section ${selectedExam.section}" else ""}.")
                                        }
                                    }
                                } else if (subjects.isEmpty()) {
                                    item {
                                        LiquidGlassCard(contentPadding = PaddingValues(16.dp)) {
                                            EmptyHint("No subjects in this exam yet. Tap the + button above to add a subject.")
                                        }
                                    }
                                } else if (bulkEntryMode && bulkSubject != null) {
                                    item {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(subjects, key = { it.id }) { sub ->
                                                LiquidGlassChip(
                                                    selected = bulkSubject.id == sub.id,
                                                    onClick = { bulkSelectedSubjectId = sub.id },
                                                    label = "${sub.subjectName} (/${sub.totalMarks.toInt()})"
                                                )
                                            }
                                        }
                                    }
                                    item {
                                        LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Text(
                                                    "Bulk Entry — ${bulkSubject.subjectName} (Max ${bulkSubject.totalMarks.toInt()})",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                classStudents.forEach { student ->
                                                    val currentMark = state.marks.firstOrNull {
                                                        it.examId == selectedExam.id &&
                                                            it.subjectId == bulkSubject.id &&
                                                            it.studentId == student.id
                                                    }?.obtainedMarks
                                                    val formatted = currentMark?.let {
                                                        if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                                                    } ?: ""
                                                    var markText by remember(selectedExam.id, student.id, bulkSubject.id, formatted) {
                                                        mutableStateOf(formatted)
                                                    }
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(student.fullName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Text(
                                                                "Roll #${student.rollNumber}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        OutlinedTextField(
                                                            value = markText,
                                                            onValueChange = { next ->
                                                                markText = next
                                                                viewModel.saveExamMark(
                                                                    selectedExam.id,
                                                                    bulkSubject.id,
                                                                    student.id,
                                                                    next,
                                                                    bulkSubject.totalMarks
                                                                )
                                                            },
                                                            singleLine = true,
                                                            shape = fieldShape,
                                                            colors = fieldColors,
                                                            keyboardOptions = KeyboardOptions(
                                                                keyboardType = KeyboardType.Decimal,
                                                                imeAction = ImeAction.Next
                                                            ),
                                                            suffix = { Text("/${bulkSubject.totalMarks.toInt()}") },
                                                            modifier = Modifier.width(124.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    items(classStudents, key = { it.id }) { student ->
                                        val existingRemark = state.remarks.firstOrNull {
                                            it.examId == selectedExam.id && it.studentId == student.id
                                        }?.remarks ?: ""
                                        var remarkText by remember(selectedExam.id, student.id, existingRemark) {
                                            mutableStateOf(existingRemark)
                                        }
                                        LiquidGlassCard(contentPadding = PaddingValues(14.dp)) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    "${student.fullName} (Roll #${student.rollNumber})",
                                                    fontWeight = FontWeight.Bold
                                                )
                                                subjects.forEach { sub ->
                                                    val currentMark = state.marks.firstOrNull {
                                                        it.examId == selectedExam.id && it.subjectId == sub.id && it.studentId == student.id
                                                    }?.obtainedMarks
                                                    val formatted = currentMark?.let {
                                                        if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                                                    } ?: ""
                                                    var markText by remember(selectedExam.id, student.id, sub.id, formatted) {
                                                        mutableStateOf(formatted)
                                                    }
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text("${sub.subjectName} (/${sub.totalMarks.toInt()})", modifier = Modifier.weight(1f))
                                                        OutlinedTextField(
                                                            value = markText,
                                                            onValueChange = { next ->
                                                                markText = next
                                                                viewModel.saveExamMark(selectedExam.id, sub.id, student.id, next, sub.totalMarks)
                                                            },
                                                            singleLine = true,
                                                            shape = fieldShape,
                                                            colors = fieldColors,
                                                            keyboardOptions = KeyboardOptions(
                                                                keyboardType = KeyboardType.Decimal,
                                                                imeAction = ImeAction.Next
                                                            ),
                                                            modifier = Modifier.width(104.dp)
                                                        )
                                                    }
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedTextField(
                                                        value = remarkText,
                                                        onValueChange = { remarkText = it },
                                                        label = { Text("Teacher Remarks") },
                                                        singleLine = true,
                                                        shape = fieldShape,
                                                        colors = fieldColors,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    LiquidGlassButton(
                                                        text = "Save",
                                                        onClick = {
                                                            viewModel.saveExamRemark(selectedExam.id, student.id, remarkText)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> if (selectedExam != null) {
                            val maxTotal = subjects.sumOf { it.totalMarks }

                            val filteredWithRank = rankedResults.mapIndexed { idx, triple ->
                                triple to (idx + 1)
                            }.filter { (triple, _) ->
                                val (st, _, pct) = triple
                                val matchesSearch = resultSearchQuery.isBlank() ||
                                    st.fullName.contains(resultSearchQuery, ignoreCase = true) ||
                                    st.rollNumber.contains(resultSearchQuery, ignoreCase = true)
                                val passed = pct >= state.activeAcademy.passingPercentage
                                val matchesStatus = when (resultPassFilter) {
                                    "Passed" -> passed
                                    "Failed" -> !passed
                                    else -> true
                                }
                                matchesSearch && matchesStatus
                            }

                            LazyColumn(
                                contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, EmsDimens.BottomBarSafePadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiquidGlassSearchBar(
                                            query = resultSearchQuery,
                                            onQueryChange = { resultSearchQuery = it },
                                            placeholder = "Search student name or roll #..."
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("All", "Passed", "Failed").forEach { status ->
                                                LiquidGlassChip(
                                                    selected = resultPassFilter == status,
                                                    onClick = { resultPassFilter = status },
                                                    label = status,
                                                    selectedAccent = when (status) {
                                                        "Passed" -> emsColors.success
                                                        "Failed" -> emsColors.danger
                                                        else -> null
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                if (filteredWithRank.isEmpty()) {
                                    item {
                                        LiquidGlassEmptyState(
                                            icon = Icons.Rounded.Assessment,
                                            message = "No student result cards match the current search or filter."
                                        )
                                    }
                                }

                                items(filteredWithRank, key = { it.first.first.id }) { (triple, rank) ->
                                    val (student, obt, pct) = triple
                                    val studentMarks = state.marks.filter {
                                        it.examId == selectedExam.id && it.studentId == student.id
                                    }
                                    val remark = state.remarks.firstOrNull {
                                        it.examId == selectedExam.id && it.studentId == student.id
                                    }?.remarks.orEmpty()

                                    ResultOverviewDmcCard(
                                        student = student,
                                        exam = selectedExam,
                                        subjects = subjects,
                                        studentMarks = studentMarks,
                                        rank = rank,
                                        obtainedTotal = obt,
                                        maxTotal = maxTotal,
                                        percentage = pct,
                                        classAveragePct = sharedClassAvgPct,
                                        passingPercentage = state.activeAcademy.passingPercentage,
                                        grade = AcademyViewModel.gradeFor(pct, state.activeAcademy),
                                        gradeForSubject = { subPct -> AcademyViewModel.gradeFor(subPct, state.activeAcademy) },
                                        teacherRemark = remark,
                                        defaultExpanded = rank == 1,
                                        onExportPdf = { viewModel.exportResultCardPdf(selectedExam, student, rank) },
                                        onShareWhatsAppText = { viewModel.shareResultSummaryViaWhatsApp(selectedExam, student, rank) },
                                        onShareWhatsAppPdf = { whatsAppShareTarget = Triple(selectedExam, student, rank) }
                                    )
                                }
                            }
                        }

                        else -> if (selectedExam != null) {
                            val maxTotal = subjects.sumOf { it.totalMarks }
                            val percentages = gradedResults.map { it.third }
                            val highest = percentages.maxOrNull() ?: 0.0
                            val lowest = percentages.minOrNull() ?: 0.0
                            val average = sharedClassAvgPct
                            val passCount = percentages.count { it >= state.activeAcademy.passingPercentage }
                            val failCount = percentages.size - passCount
                            val passRatePct = if (percentages.isEmpty()) 0.0 else (passCount * 100.0) / percentages.size

                            val classExamsOrdered = state.exams.filter { it.className == selectedExam.className }.sortedBy { it.examDate }
                            val prevExam = classExamsOrdered.lastOrNull { it.id != selectedExam.id && it.examDate <= selectedExam.examDate }
                            val prevAvg = prevExam?.let { pe ->
                                val pSubs = state.subjects.filter { it.examId == pe.id }
                                val pTot = pSubs.sumOf { it.totalMarks }
                                val pScores = classStudents.mapNotNull { st ->
                                    val ms = state.marks.filter { it.examId == pe.id && it.studentId == st.id }
                                    if (ms.isEmpty() || pTot <= 0) null
                                    else (ms.sumOf { it.obtainedMarks } / pTot) * 100.0
                                }
                                if (pScores.isEmpty()) null else pScores.average()
                            }

                            val subjectAvgs = subjects.map { sub ->
                                val subMarks = state.marks.filter { it.examId == selectedExam.id && it.subjectId == sub.id }
                                val avgPct = if (subMarks.isEmpty() || sub.totalMarks <= 0) 0.0
                                else (subMarks.map { it.obtainedMarks }.average() / sub.totalMarks) * 100.0
                                sub.subjectName to avgPct.toFloat()
                            }

                            LazyColumn(
                                contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, EmsDimens.BottomBarSafePadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            LiquidGlassCard(
                                                modifier = Modifier.weight(1f),
                                                accentTint = MaterialTheme.colorScheme.primary,
                                                contentPadding = PaddingValues(14.dp)
                                            ) {
                                                Text(
                                                    "Highest / Lowest",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    "${"%.1f".format(highest)}% / ${"%.1f".format(lowest)}%",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            LiquidGlassCard(
                                                modifier = Modifier.weight(1f),
                                                accentTint = MaterialTheme.colorScheme.secondary,
                                                contentPadding = PaddingValues(14.dp)
                                            ) {
                                                Text(
                                                    "Class Average",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    "${"%.1f".format(average)}%",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            LiquidGlassCard(
                                                modifier = Modifier.weight(1f),
                                                accentTint = if (passRatePct >= 50.0) emsColors.success else emsColors.danger,
                                                contentPadding = PaddingValues(14.dp)
                                            ) {
                                                Text(
                                                    strings.passRateLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    "${"%.1f".format(passRatePct)}%",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (passRatePct >= 50.0) emsColors.success else emsColors.danger
                                                )
                                            }
                                            LiquidGlassCard(
                                                modifier = Modifier.weight(1f),
                                                accentTint = emsColors.success,
                                                contentPadding = PaddingValues(14.dp)
                                            ) {
                                                Text(
                                                    "Evaluated",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    "${gradedResults.size} / ${classStudents.size}",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    SectionCard("Class Summary & Comparison") {
                                        Text(
                                            "Passed: $passCount  •  Failed: $failCount  (Pass threshold: ${state.activeAcademy.passingPercentage.toInt()}%)",
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (prevExam != null && prevAvg != null) {
                                            val delta = average - prevAvg
                                            val sign = if (delta >= 0) "+" else ""
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                "Compared to ${prevExam.title} (${"%.1f".format(prevAvg)}%): $sign${"%.1f".format(delta)}%",
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (delta >= 0) emsColors.success else emsColors.danger
                                            )
                                        }
                                    }
                                }
                                item {
                                    SectionCard(strings.topScoresLabel) {
                                        if (gradedResults.isEmpty()) {
                                            EmptyHint("Enter marks on the first tab to rank top scorers.")
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                gradedResults.take(5).forEachIndexed { idx, (student, obt, pct) ->
                                                    val topColor = if (pct >= state.activeAcademy.passingPercentage) emsColors.success else emsColors.danger
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                                        ) {
                                                            Text(
                                                                "#${idx + 1}",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                student.fullName,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                "Roll #${student.rollNumber} • ${"%.1f".format(obt)} / ${maxTotal.toInt()}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(topColor.copy(alpha = 0.16f))
                                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text(
                                                                "${"%.1f".format(pct)}% • ${AcademyViewModel.gradeFor(pct, state.activeAcademy)}",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = topColor
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    SectionCard("Subject-Wise Performance (%)") {
                                        if (subjectAvgs.isEmpty()) {
                                            EmptyHint("Add subjects to view subject-wise analytics.")
                                        } else {
                                            SubjectBarChart(subjectAvgs)
                                        }
                                    }
                                }
                                item {
                                    SectionCard("Class-Wise Exam Trend (Max ${maxTotal.toInt()} Marks)") {
                                        val examTrend = classExamsOrdered.map { ex ->
                                            val subs = state.subjects.filter { it.examId == ex.id }
                                            val tot = subs.sumOf { it.totalMarks }
                                            val exMarks = state.marks.filter { it.examId == ex.id }
                                            val gradedStudents = exMarks.map { it.studentId }.distinct().size.coerceAtLeast(1)
                                            if (tot <= 0 || exMarks.isEmpty()) 0f
                                            else ((exMarks.sumOf { it.obtainedMarks } / gradedStudents) / tot * 100.0).toFloat()
                                        }
                                        if (examTrend.isEmpty()) EmptyHint("No exam history yet.")
                                        else PerformanceLineChart(examTrend)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateExam) {
        var title by remember { mutableStateOf("") }
        var examType by remember { mutableStateOf(ExamType.MONTHLY) }
        var date by remember { mutableStateOf(state.todayDate) }
        var className by remember { mutableStateOf(state.students.firstOrNull()?.className ?: "Class 9") }
        var section by remember { mutableStateOf("") }
        var studyGroup by remember { mutableStateOf("Science") }
        var isUpcoming by remember { mutableStateOf(false) }
        var subjectsCsv by remember { mutableStateOf("Physics:75, Chemistry:75, Mathematics:75") }

        val customClasses = remember(state.classSubjects, state.students) {
            (state.classSubjects.map { it.className } + state.students.map { it.className })
                .filter { it.isNotBlank() && it !in PunjabCurriculum.allSupportedClasses }
                .distinct()
        }
        val availableClasses = PunjabCurriculum.allSupportedClasses + customClasses

        LiquidGlassDialog(
            onDismissRequest = { showCreateExam = false },
            title = "Create Examination / Test",
            confirmText = "Create",
            onConfirm = {
                val parsed = subjectsCsv.split(",").mapNotNull { part ->
                    val pieces = part.split(":")
                    val sName = pieces.getOrNull(0)?.trim().orEmpty()
                    val marks = pieces.getOrNull(1)?.trim()?.toDoubleOrNull() ?: 100.0
                    if (sName.isNotBlank()) sName to marks else null
                }
                viewModel.createExam(title, examType, date, className, section, studyGroup, isUpcoming, parsed) {
                    showCreateExam = false
                }
            }
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Test Type", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExamType.entries) { et ->
                        LiquidGlassChip(
                            selected = examType == et,
                            onClick = { examType = et },
                            label = et.displayName
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Exam Title*") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Class / Program", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableClasses) { cls ->
                        LiquidGlassChip(
                            selected = className == cls,
                            onClick = { className = cls },
                            label = cls
                        )
                    }
                }
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Class*") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = section,
                        onValueChange = { section = it },
                        label = { Text("Section") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = studyGroup,
                        onValueChange = { studyGroup = it },
                        label = { Text("Study Group") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Exam Date (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                LiquidGlassOutlinedButton(
                    text = "Load Class Subjects ($className • $studyGroup)",
                    minHeight = 44.dp,
                    onClick = {
                        val templates = state.classSubjects.filter {
                            it.className == className && it.studyGroup == studyGroup
                        }.ifEmpty {
                            state.classSubjects.filter { it.className == className }
                        }
                        val list = if (templates.isNotEmpty()) {
                            templates.map { "${it.subjectName}:${it.maxMarks.toInt()}" }
                        } else {
                            PunjabCurriculum.defaultSubjectsFor(className, studyGroup)
                                .map { "${it.subjectName}:${it.maxMarks.toInt()}" }
                        }
                        subjectsCsv = list.joinToString(", ")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subjectsCsv,
                    onValueChange = { subjectsCsv = it },
                    label = { Text("Subjects (Name:Marks, ...)") },
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mark as Upcoming Test")
                    Switch(checked = isUpcoming, onCheckedChange = { isUpcoming = it })
                }
            }
        }
    }

    if (showAddSubject && selectedExam != null) {
        var subName by remember { mutableStateOf("") }
        var maxMarks by remember { mutableStateOf("100") }
        LiquidGlassDialog(
            onDismissRequest = { showAddSubject = false },
            title = "Add Subject",
            subtitle = selectedExam.title,
            confirmText = "Add",
            onConfirm = {
                viewModel.addSubjectToExam(selectedExam.id, subName, maxMarks) {
                    showAddSubject = false
                }
            }
        ) {
            OutlinedTextField(
                value = subName,
                onValueChange = { subName = it },
                label = { Text("Subject Name*") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = maxMarks,
                onValueChange = { maxMarks = it },
                label = { Text("Total Marks") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    whatsAppShareTarget?.let { (exam, student, rank) ->
        LiquidGlassDialog(
            onDismissRequest = { whatsAppShareTarget = null },
            title = "Share DMC PDF via WhatsApp",
            subtitle = "${student.fullName} • Rank ${PdfReportGenerator.ordinalRank(rank)}",
            confirmText = "Share PDF",
            onConfirm = {
                viewModel.shareResultCardViaWhatsApp(exam, student, rank)
                whatsAppShareTarget = null
            }
        ) {
            Text(
                "Generate official Detailed Marks Certificate (DMC) PDF for ${student.fullName} (Roll #${student.rollNumber}) and open WhatsApp share sheet?"
            )
            Text(
                "Parent Contact: ${student.parentContactNumber.ifBlank { student.contactNumber.ifBlank { "Not specified (select chat in WhatsApp)" } }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    deletingExam?.let { ex ->
        LiquidGlassDialog(
            onDismissRequest = { deletingExam = null },
            title = "Delete Examination",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteExam(ex)
                deletingExam = null
            }
        ) {
            Text("Delete ${ex.title} and all recorded marks?")
        }
    }
}

@Composable
private fun ResultOverviewDmcCard(
    student: StudentEntity,
    exam: ExamEntity,
    subjects: List<ExamSubjectEntity>,
    studentMarks: List<ExamMarkEntity>,
    rank: Int,
    obtainedTotal: Double,
    maxTotal: Double,
    percentage: Double,
    classAveragePct: Double,
    passingPercentage: Double,
    grade: String,
    gradeForSubject: (Double) -> String,
    teacherRemark: String,
    defaultExpanded: Boolean,
    onExportPdf: () -> Unit,
    onShareWhatsAppText: () -> Unit,
    onShareWhatsAppPdf: () -> Unit
) {
    val passed = percentage >= passingPercentage
    val statusColor = if (passed) EmeraldSuccess else CrimsonDanger
    val brand = LocalBrandPalette.current
    val animatedSweep by animateFloatAsState(
        targetValue = ((percentage / 100.0).toFloat().coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "dmc_ring_sweep"
    )
    var expanded by remember(exam.id, student.id) { mutableStateOf(defaultExpanded) }
    val deltaVsAvg = percentage - classAveragePct
    val deltaSign = if (deltaVsAvg >= 0) "+" else ""

    LiquidGlassCard(
        accentTint = statusColor,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 8.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(brand.primary, statusColor, brand.secondary, brand.primary)
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${"%.0f".format(percentage)}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Roll #${student.rollNumber} • ${student.className}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Obtained: ${"%.1f".format(obtainedTotal)} / ${maxTotal.toInt()} (${"%.1f".format(percentage)}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Class Avg: ${"%.1f".format(classAveragePct)}% ($deltaSign${"%.1f".format(deltaVsAvg)}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (deltaVsAvg >= 0) EmeraldSuccess else AmberWarning
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(brand.primary, brand.secondary)))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Grade $grade",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Rank ${PdfReportGenerator.ordinalRank(rank)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusColor.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (passed) "PASS" else "FAIL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }
            }

            if (subjects.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Subject-Wise Marks Breakdown (${subjects.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = expanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        subjects.forEach { sub ->
                            val obt = studentMarks.firstOrNull { it.subjectId == sub.id }?.obtainedMarks ?: 0.0
                            val subPct = if (sub.totalMarks > 0) (obt / sub.totalMarks) * 100.0 else 0.0
                            val subPassed = subPct >= passingPercentage
                            val subGrade = gradeForSubject(subPct)
                            val obtStr = if (obt % 1.0 == 0.0) obt.toInt().toString() else "%.1f".format(obt)
                            val barColor = when {
                                subPct >= 75.0 -> EmeraldSuccess
                                subPassed -> brand.primary
                                else -> CrimsonDanger
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = sub.subjectName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$obtStr / ${sub.totalMarks.toInt()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(barColor.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = subGrade,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = barColor
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (subPct / 100.0).toFloat().coerceIn(0f, 1f) },
                                    color = barColor,
                                    trackColor = barColor.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                        if (teacherRemark.isNotBlank()) {
                            Text(
                                text = "Teacher Remarks: $teacherRemark",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LiquidGlassButton(
                    text = "DMC PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1.15f)
                )
                LiquidGlassOutlinedButton(
                    text = "WA Text",
                    icon = Icons.Rounded.Chat,
                    accentColor = EmeraldSuccess,
                    minHeight = 48.dp,
                    onClick = onShareWhatsAppText,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassOutlinedButton(
                    text = "WA PDF",
                    icon = Icons.Rounded.Send,
                    accentColor = EmeraldSuccess,
                    minHeight = 48.dp,
                    onClick = onShareWhatsAppPdf,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SubjectBarChart(items: List<Pair<String, Float>>) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(136.dp)) {
            for (step in 1..3) {
                val y = size.height * (step / 4f)
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }
            val barWidth = ((size.width / items.size.coerceAtLeast(1)) * 0.55f).coerceIn(14.dp.toPx(), 44.dp.toPx())
            val spacing = size.width / items.size.coerceAtLeast(1)
            items.forEachIndexed { idx, (_, pct) ->
                val left = idx * spacing + (spacing - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (pct > 0f) {
                    val h = (size.height * (pct / 100f).coerceIn(0.02f, 1f))
                    drawRoundRect(
                        color = if (idx % 2 == 0) primary else secondary,
                        topLeft = Offset(left, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        items.forEach { (name, pct) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("${"%.1f".format(pct)}%", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
