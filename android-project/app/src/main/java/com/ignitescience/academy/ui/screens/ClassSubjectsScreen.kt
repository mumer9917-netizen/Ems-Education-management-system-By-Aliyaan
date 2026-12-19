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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.curriculum.PunjabCurriculum
import com.ignitescience.academy.data.entity.ClassSubjectTemplateEntity
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassFab
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun ClassSubjectsScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    val strings = LocalStrings.current
    val allClassChips = remember(state.classSubjects, state.students) {
        (PunjabCurriculum.allSupportedClasses +
            state.classSubjects.map { it.className } +
            state.students.map { it.className }).distinct()
    }
    var selectedClass by remember { mutableStateOf("Class 9") }
    val suggestedGroups = remember(selectedClass) { PunjabCurriculum.suggestedGroupsForClass(selectedClass) }
    var selectedGroup by remember(selectedClass) { mutableStateOf(suggestedGroups.first()) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ClassSubjectTemplateEntity?>(null) }
    var deleting by remember { mutableStateOf<ClassSubjectTemplateEntity?>(null) }
    var showCustomClassDialog by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val subjects = remember(state.classSubjects, selectedClass, selectedGroup) {
        state.classSubjects.filter { it.className == selectedClass && it.studyGroup == selectedGroup }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            LiquidGlassFab(
                onClick = { editing = null; showForm = true },
                label = "Add Subject",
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Class / Program (9th–12th, AIOU, BA/BS & Custom)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassChip(
                    selected = false,
                    onClick = { showCustomClassDialog = true },
                    label = "Custom Class",
                    leadingIcon = Icons.Rounded.Add
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allClassChips) { cls ->
                    LiquidGlassChip(
                        selected = selectedClass == cls,
                        onClick = { selectedClass = cls },
                        label = cls
                    )
                }
            }

            Text(
                "Study Group / Program Track",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PunjabCurriculum.studyGroups) { grp ->
                    LiquidGlassChip(
                        selected = selectedGroup == grp,
                        onClick = { selectedGroup = grp },
                        label = grp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${subjects.size} Subjects Configured",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassOutlinedButton(
                    text = "Punjab Preset",
                    icon = Icons.Rounded.Refresh,
                    minHeight = 44.dp,
                    onClick = { viewModel.loadPunjabPresetForClass(selectedClass, selectedGroup) }
                )
            }

            if (subjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = EmsDimens.BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.AutoStories,
                        message = "No subjects configured for $selectedClass ($selectedGroup). Tap + Add Subject to define subjects & course codes (e.g. CS-101, 311) or load the Punjab Board preset."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    items(subjects, key = { it.id }) { sub ->
                        LiquidGlassCard(
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(sub.subjectName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        if (sub.courseCode.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = sub.courseCode,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        "Max Marks: ${sub.maxMarks.toInt()} • ${if (sub.isCompulsory) "Compulsory" else "Optional"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Edit,
                                    contentDescription = strings.edit,
                                    onClick = { editing = sub; showForm = true },
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerTint = MaterialTheme.colorScheme.primary,
                                    size = 40.dp,
                                    iconSize = 18.dp
                                )
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Delete,
                                    contentDescription = strings.delete,
                                    onClick = { deleting = sub },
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

    if (showCustomClassDialog) {
        var customClassInput by remember { mutableStateOf("") }
        LiquidGlassDialog(
            onDismissRequest = { showCustomClassDialog = false },
            title = "Select or Create Custom Class",
            subtitle = "Supports AIOU, BA/B.Sc, BS, Diploma, or custom grades",
            confirmText = "Use Class",
            onConfirm = {
                val cleaned = customClassInput.trim()
                if (cleaned.isNotBlank()) {
                    selectedClass = cleaned
                    showCustomClassDialog = false
                }
            }
        ) {
            OutlinedTextField(
                value = customClassInput,
                onValueChange = { customClassInput = it },
                label = { Text("Class / Program Name (e.g. AIOU BA Sem 1)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showForm) {
        var subjectName by remember { mutableStateOf(editing?.subjectName ?: "") }
        var courseCode by remember { mutableStateOf(editing?.courseCode ?: "") }
        var maxMarks by remember { mutableStateOf((editing?.maxMarks ?: 100.0).toInt().toString()) }
        var isCompulsory by remember { mutableStateOf(editing?.isCompulsory ?: true) }

        LiquidGlassDialog(
            onDismissRequest = { showForm = false },
            title = if (editing == null) "Add Subject ($selectedClass)" else "Edit Subject",
            subtitle = "$selectedClass • $selectedGroup",
            confirmText = strings.save,
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.saveClassSubjectTemplate(
                    id = editing?.id ?: 0L,
                    className = selectedClass,
                    studyGroup = selectedGroup,
                    subjectName = subjectName,
                    maxMarksText = maxMarks,
                    isCompulsory = isCompulsory,
                    onSuccess = { showForm = false },
                    courseCode = courseCode
                )
            }
        ) {
            OutlinedTextField(
                value = subjectName,
                onValueChange = { subjectName = it },
                label = { Text("Subject Name*") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = courseCode,
                onValueChange = { courseCode = it },
                label = { Text("Course Code (Optional, e.g. CS-101 / 311)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = maxMarks,
                onValueChange = { maxMarks = it },
                label = { Text("Total / Max Marks*") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Compulsory Subject")
                Switch(checked = isCompulsory, onCheckedChange = { isCompulsory = it })
            }
        }
    }

    deleting?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deleting = null },
            title = strings.confirmDelete,
            confirmText = strings.delete,
            dismissText = strings.cancel,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteClassSubjectTemplate(target)
                deleting = null
            }
        ) {
            Text("Remove ${target.subjectName} from $selectedClass ($selectedGroup)?")
        }
    }
}
