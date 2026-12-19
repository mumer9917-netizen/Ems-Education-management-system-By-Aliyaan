package com.ignitescience.academy.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.curriculum.PunjabCurriculum
import com.ignitescience.academy.data.entity.StudyPlanEntity
import com.ignitescience.academy.data.entity.StudyPlanPeriod
import com.ignitescience.academy.data.entity.TaskPriority
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassFab
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun StudyPlannerScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    val strings = LocalStrings.current
    val emsColors = LocalEmsColors.current
    var selectedPeriod by remember { mutableStateOf<StudyPlanPeriod?>(null) }
    var selectedStatus by remember { mutableStateOf("ALL") } // ALL, PENDING, COMPLETED
    var selectedClass by remember { mutableStateOf("All") }
    var showForm by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<StudyPlanEntity?>(null) }
    var deletingPlan by remember { mutableStateOf<StudyPlanEntity?>(null) }
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val availableClasses = remember(state.students, state.studyPlans) {
        (listOf("All") + (PunjabCurriculum.allSupportedClasses + state.students.map { it.className } + state.studyPlans.map { it.className }).distinct())
    }

    val filtered = remember(state.studyPlans, selectedPeriod, selectedStatus, selectedClass) {
        state.studyPlans.filter { p ->
            (selectedPeriod == null || p.period == selectedPeriod) &&
                (selectedClass == "All" || p.className == selectedClass) &&
                when (selectedStatus) {
                    "PENDING" -> !p.isCompleted
                    "COMPLETED" -> p.isCompleted
                    else -> true
                }
        }
    }

    val total = state.studyPlans.size
    val completed = state.completedStudyTasksCount
    val remaining = state.pendingStudyTasksCount
    val progress = if (total == 0) 0f else completed.toFloat() / total.toFloat()

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            LiquidGlassFab(
                onClick = { editingPlan = null; showForm = true },
                label = strings.addStudyPlan,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = EmsDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            LiquidGlassCard(
                shape = RoundedCornerShape(18.dp),
                accentTint = MaterialTheme.colorScheme.primary,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Study Progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "$completed / $total Completed ($remaining Remaining)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    LiquidGlassChip(selected = selectedPeriod == null, onClick = { selectedPeriod = null }, label = "All Plans")
                }
                items(StudyPlanPeriod.entries) { per ->
                    LiquidGlassChip(
                        selected = selectedPeriod == per,
                        onClick = { selectedPeriod = per },
                        label = per.name.replace("_", " ")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "All ($total)", "PENDING" to "Remaining ($remaining)", "COMPLETED" to "Done ($completed)").forEach { (key, label) ->
                    LiquidGlassChip(
                        selected = selectedStatus == key,
                        onClick = { selectedStatus = key },
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableClasses) { cls ->
                    LiquidGlassChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = cls)
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = EmsDimens.BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.EventNote,
                        message = "No study tasks found. Tap + to create daily, weekly, monthly, or exam prep schedules."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    items(filtered, key = { it.id }) { plan ->
                        val studentName = plan.studentId?.let { sid -> state.students.firstOrNull { it.id == sid }?.fullName }
                        val priorityColor = when (plan.priority) {
                            TaskPriority.HIGH -> emsColors.danger
                            TaskPriority.MEDIUM -> emsColors.warning
                            TaskPriority.LOW -> emsColors.success
                        }
                        LiquidGlassCard(
                            shape = RoundedCornerShape(18.dp),
                            accentTint = priorityColor,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Checkbox(
                                    checked = plan.isCompleted,
                                    onCheckedChange = { viewModel.toggleStudyPlanCompleted(plan) }
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = plan.title,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (plan.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(priorityColor.copy(alpha = 0.16f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = plan.priority.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = priorityColor
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${plan.className} • ${plan.subjectName}${if (plan.chapter.isNotBlank()) " (${plan.chapter})" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (plan.description.isNotBlank()) {
                                        Text(
                                            plan.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${plan.period.name.replace("_", " ")} • Due ${plan.deadline}${if (studentName != null) " • $studentName" else ""}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Edit,
                                    contentDescription = strings.edit,
                                    onClick = { editingPlan = plan; showForm = true },
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerTint = MaterialTheme.colorScheme.primary,
                                    size = 40.dp,
                                    iconSize = 18.dp
                                )
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Delete,
                                    contentDescription = strings.delete,
                                    onClick = { deletingPlan = plan },
                                    tint = MaterialTheme.colorScheme.error,
                                    containerTint = MaterialTheme.colorScheme.error,
                                    size = 40.dp,
                                    iconSize = 18.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var period by remember { mutableStateOf(editingPlan?.period ?: StudyPlanPeriod.DAILY) }
        var className by remember { mutableStateOf(editingPlan?.className ?: state.students.firstOrNull()?.className ?: "Class 9") }
        var selectedStudentId by remember { mutableStateOf(editingPlan?.studentId) }
        var subjectName by remember { mutableStateOf(editingPlan?.subjectName ?: "") }
        var chapter by remember { mutableStateOf(editingPlan?.chapter ?: "") }
        var title by remember { mutableStateOf(editingPlan?.title ?: "") }
        var description by remember { mutableStateOf(editingPlan?.description ?: "") }
        var deadline by remember { mutableStateOf(editingPlan?.deadline ?: state.todayDate) }
        var priority by remember { mutableStateOf(editingPlan?.priority ?: TaskPriority.MEDIUM) }

        val classStudents = state.students.filter { it.className == className }

        LiquidGlassDialog(
            onDismissRequest = { showForm = false },
            title = if (editingPlan == null) "Create Study Plan" else "Edit Study Plan",
            confirmText = strings.save,
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.saveStudyPlan(
                    id = editingPlan?.id ?: 0L,
                    period = period,
                    className = className,
                    studentId = selectedStudentId,
                    subjectName = subjectName,
                    chapter = chapter,
                    title = title,
                    description = description,
                    deadline = deadline,
                    priority = priority,
                    isCompleted = editingPlan?.isCompleted ?: false,
                    onSuccess = { showForm = false }
                )
            }
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Plan Type", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StudyPlanPeriod.entries) { p ->
                        LiquidGlassChip(selected = period == p, onClick = { period = p }, label = p.name.replace("_", " "))
                    }
                }
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Class (e.g. Class 9)*") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (classStudents.isNotEmpty()) {
                    Text("Assign to Student (Optional)", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            LiquidGlassChip(selected = selectedStudentId == null, onClick = { selectedStudentId = null }, label = "Entire Class")
                        }
                        items(classStudents, key = { it.id }) { st ->
                            LiquidGlassChip(selected = selectedStudentId == st.id, onClick = { selectedStudentId = st.id }, label = st.fullName)
                        }
                    }
                }
                OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Subject*") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter / Unit") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Study Task Title*") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description / Topics") }, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Deadline (YYYY-MM-DD)") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                Text("Priority", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { pr ->
                        LiquidGlassChip(selected = priority == pr, onClick = { priority = pr }, label = pr.name)
                    }
                }
            }
        }
    }

    deletingPlan?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deletingPlan = null },
            title = strings.confirmDelete,
            confirmText = strings.delete,
            dismissText = strings.cancel,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteStudyPlan(target)
                deletingPlan = null
            }
        ) {
            Text("Delete study task \"${target.title}\"?")
        }
    }
}
