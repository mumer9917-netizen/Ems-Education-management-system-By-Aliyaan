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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.entity.NoticeCategory
import com.ignitescience.academy.data.entity.NoticeEntity
import com.ignitescience.academy.data.entity.TimetableEntryEntity
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassFab
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun TimetableScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    val days = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")
    var selectedDay by remember { mutableStateOf("MONDAY") }
    var selectedClass by remember { mutableStateOf("All") }
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TimetableEntryEntity?>(null) }
    var deleting by remember { mutableStateOf<TimetableEntryEntity?>(null) }
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val classes = remember(state.students, state.timetable) {
        (listOf("All") + (state.students.map { it.className } + state.timetable.map { it.className }).distinct().sorted())
    }
    val entries = state.timetable.filter {
        it.dayOfWeek == selectedDay && (selectedClass == "All" || it.className == selectedClass)
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            LiquidGlassFab(
                onClick = {
                    editing = null
                    showDialog = true
                },
                label = "Add Slot",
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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(days) { d ->
                    LiquidGlassChip(selected = selectedDay == d, onClick = { selectedDay = d }, label = d.take(3))
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(classes) { c ->
                    LiquidGlassChip(selected = selectedClass == c, onClick = { selectedClass = c }, label = c)
                }
            }
            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = EmsDimens.BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.CalendarMonth,
                        message = "No classes scheduled on $selectedDay."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    items(entries, key = { it.id }) { e ->
                        LiquidGlassCard(shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${e.subjectName} • ${e.className}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${e.startTime} - ${e.endTime} | Teacher: ${e.teacherName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Edit,
                                    contentDescription = "Edit Slot",
                                    onClick = { editing = e; showDialog = true },
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerTint = MaterialTheme.colorScheme.primary,
                                    size = 40.dp,
                                    iconSize = 18.dp
                                )
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Delete,
                                    contentDescription = "Delete Slot",
                                    onClick = { deleting = e },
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

    if (showDialog) {
        var cls by remember { mutableStateOf(editing?.className ?: (if (selectedClass == "All") "Class 9" else selectedClass)) }
        var day by remember { mutableStateOf(editing?.dayOfWeek ?: selectedDay) }
        var sub by remember { mutableStateOf(editing?.subjectName ?: "") }
        var teacher by remember { mutableStateOf(editing?.teacherName ?: "") }
        var start by remember { mutableStateOf(editing?.startTime ?: "04:00 PM") }
        var end by remember { mutableStateOf(editing?.endTime ?: "04:45 PM") }

        LiquidGlassDialog(
            onDismissRequest = { showDialog = false },
            title = if (editing == null) "Add Timetable Slot" else "Edit Timetable Slot",
            confirmText = "Save",
            onConfirm = {
                viewModel.saveTimetableEntry(editing?.id ?: 0L, cls, day, sub, teacher, start, end) {
                    showDialog = false
                }
            }
        ) {
            OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Class") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = day, onValueChange = { day = it.uppercase() }, label = { Text("Day (MONDAY..SATURDAY)") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sub, onValueChange = { sub = it }, label = { Text("Subject") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Teacher Name") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Time") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Time") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        }
    }

    deleting?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deleting = null },
            title = "Delete Timetable Slot",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTimetableEntry(target)
                deleting = null
            }
        ) {
            Text("Delete ${target.subjectName} (${target.className}) on ${target.dayOfWeek}?")
        }
    }
}

@Composable
fun NoticesScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<NoticeEntity?>(null) }
    var deleting by remember { mutableStateOf<NoticeEntity?>(null) }
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val emsColors = LocalEmsColors.current
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            LiquidGlassFab(
                onClick = { editing = null; showDialog = true },
                label = "Add Notice",
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
            )
        }
    ) { padding ->
        if (state.notices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = EmsDimens.ScreenPadding)
                    .padding(bottom = EmsDimens.BottomBarSafePadding),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassEmptyState(
                    icon = Icons.Rounded.Campaign,
                    message = "No announcements yet. Tap Add Notice to post a notice."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 160.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notices, key = { it.id }) { n ->
                    val catColor = when (n.category) {
                        NoticeCategory.URGENT -> emsColors.danger
                        NoticeCategory.EXAM -> emsColors.warning
                        NoticeCategory.HOLIDAY -> emsColors.success
                        else -> MaterialTheme.colorScheme.primary
                    }
                    LiquidGlassCard(
                        shape = RoundedCornerShape(18.dp),
                        accentTint = catColor,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(n.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(n.category.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = catColor)
                                }
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Edit,
                                    contentDescription = "Edit Notice",
                                    onClick = { editing = n; showDialog = true },
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerTint = MaterialTheme.colorScheme.primary,
                                    size = 40.dp,
                                    iconSize = 18.dp
                                )
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.Delete,
                                    contentDescription = "Delete Notice",
                                    onClick = { deleting = n },
                                    tint = MaterialTheme.colorScheme.error,
                                    containerTint = MaterialTheme.colorScheme.error,
                                    size = 40.dp,
                                    iconSize = 18.dp
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(n.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf(editing?.title ?: "") }
        var body by remember { mutableStateOf(editing?.body ?: "") }
        var category by remember { mutableStateOf(editing?.category ?: NoticeCategory.GENERAL) }

        LiquidGlassDialog(
            onDismissRequest = { showDialog = false },
            title = if (editing == null) "Publish Notice" else "Edit Notice",
            confirmText = "Save",
            onConfirm = {
                viewModel.saveNotice(editing?.id ?: 0L, title, body, category) {
                    showDialog = false
                }
            }
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NoticeCategory.entries) { cat ->
                    LiquidGlassChip(selected = category == cat, onClick = { category = cat }, label = cat.name)
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Announcement Text") }, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        }
    }

    deleting?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deleting = null },
            title = "Delete Notice",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteNotice(target)
                deleting = null
            }
        ) {
            Text("Delete notice \"${target.title}\"?")
        }
    }
}

@Composable
fun ReportsScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = EmsDimens.ScreenPadding,
            top = EmsDimens.ScreenPadding,
            end = EmsDimens.ScreenPadding,
            bottom = EmsDimens.BottomBarSafePadding
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ReportCard("Student Directory PDF", "Complete list of admitted students with roll numbers & fee status") {
                viewModel.exportStudentListPdf()
            }
        }
        item {
            ReportCard("Today's Attendance Report", "Present, Absent, and Leave status for ${state.todayDate}") {
                viewModel.exportAttendancePdf(state.todayDate)
            }
        }
        item {
            ReportCard("Monthly Fee Collection Report", "All fee receipts collected in ${state.currentMonth}") {
                viewModel.exportCollectionReportPdf(state.currentMonth)
            }
        }
        item {
            ReportCard("Pending Fee Report", "Students with unpaid or partial balance for ${state.currentMonth}") {
                viewModel.exportPendingFeeReportPdf(state.currentMonth)
            }
        }
        item {
            ReportCard("Class Timetable PDF", "Weekly class schedule across all classes") {
                viewModel.exportTimetablePdf("All")
            }
        }
        state.exams.firstOrNull()?.let { latestExam ->
            item {
                ReportCard("Latest Exam Report (${latestExam.title})", "Ranked class performance & grades") {
                    viewModel.exportExamReportPdf(latestExam)
                }
            }
        }
    }
}

@Composable
private fun ReportCard(title: String, subtitle: String, onGenerate: () -> Unit) {
    LiquidGlassCard(shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LiquidGlassButton(
                text = "PDF",
                icon = Icons.Rounded.PictureAsPdf,
                onClick = onGenerate
            )
        }
    }
}
