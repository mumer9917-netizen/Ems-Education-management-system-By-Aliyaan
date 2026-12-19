package com.ignitescience.academy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.entity.AttendanceStatus
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassTabRow
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun AttendanceScreen(state: AcademyUiState, viewModel: AcademyViewModel) {
    val strings = LocalStrings.current
    var tab by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(state.todayDate) }
    var selectedClass by remember { mutableStateOf("All") }
    var selectedMonth by remember { mutableStateOf(state.currentMonth) }
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    val emsColors = LocalEmsColors.current
    val classes = remember(state.activeStudents) {
        listOf("All") + state.activeStudents.map { it.className }.distinct().sorted()
    }
    val students = remember(state.activeStudents, selectedClass) {
        state.activeStudents.filter { selectedClass == "All" || it.className == selectedClass }
    }
    val dateMap = remember(state.attendance, selectedDate) {
        state.attendance.filter { it.date == selectedDate }.associateBy { it.studentId }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LiquidGlassTabRow(
            tabs = listOf("Daily Register", "Monthly Calendar"),
            selectedIndex = tab,
            onSelect = { tab = it }
        )

        if (tab == 0) {
            val presentCount = students.count { dateMap[it.id]?.status == AttendanceStatus.PRESENT }
            val absentCount = students.count { dateMap[it.id]?.status == AttendanceStatus.ABSENT }
            val leaveCount = students.count { dateMap[it.id]?.status == AttendanceStatus.LEAVE }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = EmsDimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = selectedDate,
                        onValueChange = { selectedDate = it },
                        label = {
                            Text(
                                "Date (YYYY-MM-DD)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.weight(1.35f)
                    )
                    LiquidGlassButton(
                        text = "All Present",
                        onClick = { viewModel.markClassAttendanceBulk(selectedClass, selectedDate, AttendanceStatus.PRESENT) }
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(classes) { cls ->
                        LiquidGlassChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = cls)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Present: $presentCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = emsColors.success
                    )
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "Absent: $absentCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = emsColors.danger
                    )
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "Leave: $leaveCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = emsColors.warning
                    )
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = EmsDimens.BottomBarSafePadding)
                ) {
                    items(students, key = { it.id }) { s ->
                        val current = dateMap[s.id]?.status
                        LiquidGlassCard(
                            shape = RoundedCornerShape(18.dp),
                            accentTint = when (current) {
                                AttendanceStatus.PRESENT -> emsColors.success
                                AttendanceStatus.ABSENT -> emsColors.danger
                                AttendanceStatus.LEAVE -> emsColors.warning
                                null -> null
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        s.fullName,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${s.className} • Roll #${s.rollNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (current == AttendanceStatus.ABSENT) {
                                    LiquidGlassIconButton(
                                        icon = Icons.Rounded.Send,
                                        contentDescription = "Send WhatsApp Absence Alert",
                                        onClick = { viewModel.launchWhatsAppAbsenceAlert(s, selectedDate) },
                                        tint = emsColors.danger,
                                        containerTint = emsColors.danger,
                                        size = 38.dp,
                                        iconSize = 17.dp
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill("P", current == AttendanceStatus.PRESENT, emsColors.success) {
                                        viewModel.markAttendance(s.id, selectedDate, AttendanceStatus.PRESENT)
                                    }
                                    StatusPill("A", current == AttendanceStatus.ABSENT, emsColors.danger) {
                                        viewModel.markAttendance(s.id, selectedDate, AttendanceStatus.ABSENT)
                                    }
                                    StatusPill("L", current == AttendanceStatus.LEAVE, emsColors.warning) {
                                        viewModel.markAttendance(s.id, selectedDate, AttendanceStatus.LEAVE)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = EmsDimens.ScreenPadding,
                    top = 8.dp,
                    end = EmsDimens.ScreenPadding,
                    bottom = EmsDimens.BottomBarSafePadding
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = selectedMonth,
                        onValueChange = { selectedMonth = it },
                        label = { Text("Month (YYYY-MM)") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    SectionCard("Monthly Calendar ($selectedMonth)") {
                        val monthRecords = state.attendance.filter { it.date.startsWith(selectedMonth) }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (week in 0 until 5) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    for (d in 1..7) {
                                        val day = week * 7 + d
                                        if (day <= 31) {
                                            val dateStr = "$selectedMonth-${day.toString().padStart(2, '0')}"
                                            val dayRecs = monthRecords.filter { it.date == dateStr }
                                            val bg = when {
                                                dayRecs.isEmpty() -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                dayRecs.count { it.status == AttendanceStatus.PRESENT } >= dayRecs.size / 2.0 -> emsColors.success.copy(alpha = 0.28f)
                                                else -> emsColors.danger.copy(alpha = 0.28f)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(bg)
                                                    .clickable {
                                                        selectedDate = dateStr
                                                        tab = 0
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "$day",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        } else {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                items(students, key = { it.id }) { s ->
                    val recs = state.attendance.filter { it.studentId == s.id && it.date.startsWith(selectedMonth) }
                    val pres = recs.count { it.status == AttendanceStatus.PRESENT }
                    val pct = if (recs.isEmpty()) 0.0 else (pres * 100.0 / recs.size)
                    LiquidGlassCard(shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    s.fullName,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("Present $pres / ${recs.size} days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${"%.1f".format(pct)}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (selected) color else color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = if (selected) 0.9f else 0.32f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else color,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
