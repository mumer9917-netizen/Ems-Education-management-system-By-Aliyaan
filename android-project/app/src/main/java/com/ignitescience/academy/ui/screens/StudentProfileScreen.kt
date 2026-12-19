package com.ignitescience.academy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.entity.AttendanceStatus
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

@Composable
fun StudentProfileScreen(
    studentId: Long,
    state: AcademyUiState,
    viewModel: AcademyViewModel,
    onBack: () -> Unit
) {
    val student = state.students.firstOrNull { it.id == studentId }
    if (student == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Student record not found.", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            LiquidGlassButton(text = "Back", onClick = onBack)
        }
        return
    }

    val attendance = state.attendance.filter { it.studentId == student.id }.sortedByDescending { it.date }
    val presentCount = attendance.count { it.status == AttendanceStatus.PRESENT }
    val attendancePct = if (attendance.isEmpty()) 0.0 else (presentCount * 100.0 / attendance.size)
    val fees = state.fees.filter { it.studentId == student.id }.sortedByDescending { it.feeMonth }
    val performance = state.computeStudentPerformance(student.id)

    val examHistory = state.exams.mapNotNull { exam ->
        val subs = state.subjects.filter { it.examId == exam.id }
        val marks = state.marks.filter { it.examId == exam.id && it.studentId == student.id }
        if (subs.isEmpty() || marks.isEmpty()) null
        else {
            val tot = subs.sumOf { it.totalMarks }
            val obt = subs.sumOf { s -> marks.firstOrNull { it.subjectId == s.id }?.obtainedMarks ?: 0.0 }
            val pct = if (tot > 0) (obt / tot) * 100.0 else 0.0
            Triple(exam.title, obt to tot, pct)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = EmsDimens.ScreenPadding,
            top = 12.dp,
            end = EmsDimens.ScreenPadding,
            bottom = EmsDimens.BottomBarSafePadding
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LiquidGlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                Text(
                    text = "Student Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = "Report PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    onClick = { viewModel.exportStudentProfilePdf(student) }
                )
            }
        }

        item {
            LiquidGlassCard(
                shape = RoundedCornerShape(EmsDimens.CardRadius),
                accentTint = MaterialTheme.colorScheme.primary,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StudentAvatar(photoPath = student.photoPath, sizeDp = 66)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(student.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Father: ${student.fatherName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${student.className}${if (student.section.isNotBlank()) " (${student.section})" else ""} • ${student.studyGroup} • Roll #${student.rollNumber}",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard(
                    title = "Exam Avg",
                    value = "${"%.1f".format(performance.averageExamPct)}%",
                    sub = "Grade ${AcademyViewModel.gradeFor(performance.averageExamPct, state.activeAcademy)}",
                    accent = MaterialTheme.colorScheme.primary,
                    icon = Icons.Rounded.Assessment,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Attendance",
                    value = "${"%.1f".format(attendancePct)}%",
                    sub = "$presentCount / ${attendance.size} days",
                    accent = LocalEmsColors.current.success,
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Monthly Fee",
                    value = "${state.activeAcademy.currency} ${student.monthlyFee.toInt()}",
                    sub = if (student.isActive) "Active" else "Inactive",
                    accent = MaterialTheme.colorScheme.secondary,
                    icon = Icons.Rounded.Payments,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionCard("Performance Report Summary") {
                InfoLine("Overall Exam Average", "${"%.1f".format(performance.averageExamPct)}%")
                InfoLine("Overall Attendance", "${"%.1f".format(attendancePct)}%")
                Spacer(Modifier.height(6.dp))
                Text("Subject Strengths (>=75%)", fontWeight = FontWeight.SemiBold, color = LocalEmsColors.current.success, style = MaterialTheme.typography.labelMedium)
                Text(
                    if (performance.strengths.isEmpty()) "No subjects >=75% recorded yet." else performance.strengths.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text("Areas Needing Improvement (<50%)", fontWeight = FontWeight.SemiBold, color = LocalEmsColors.current.danger, style = MaterialTheme.typography.labelMedium)
                Text(
                    if (performance.improvementAreas.isEmpty()) "No weak subjects identified." else performance.improvementAreas.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (performance.monthlySummaries.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Monthly Exam Summaries", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                    performance.monthlySummaries.forEach { (ym, avg) ->
                        InfoLine(ym, "${"%.1f".format(avg)}% • Grade ${AcademyViewModel.gradeFor(avg, state.activeAcademy)}")
                    }
                }
            }
        }

        item {
            SectionCard("Personal & Admission Details") {
                InfoLine("Student Code", student.studentCode)
                InfoLine("Admission Date", student.admissionDate)
                InfoLine("Monthly Fee", "${state.activeAcademy.currency} ${student.monthlyFee.toInt()}")
                InfoLine("Contact", student.contactNumber.ifBlank { "—" })
                InfoLine("Parent Contact", student.parentContactNumber.ifBlank { "—" })
                InfoLine("Address", student.address.ifBlank { "—" })
                InfoLine("Status", if (student.isActive) "Active" else "Inactive")
                if (student.notes.isNotBlank()) InfoLine("Notes", student.notes)
            }
        }

        item {
            SectionCard("Attendance History (${"%.1f".format(attendancePct)}% Present)") {
                if (attendance.isEmpty()) {
                    EmptyHint("No attendance entries yet.")
                } else {
                    attendance.take(10).forEach { a ->
                        InfoLine(a.date, a.status.name)
                    }
                }
            }
        }

        item {
            SectionCard("Fee Payment History") {
                if (fees.isEmpty()) {
                    EmptyHint("No fee payments recorded.")
                } else {
                    fees.forEach { f ->
                        InfoLine(
                            "${f.feeMonth} (#${f.receiptNumber})",
                            "Paid ${state.activeAcademy.currency} ${f.amountPaid.toInt()} • Bal ${f.remainingBalance.toInt()}"
                        )
                    }
                }
            }
        }

        item {
            SectionCard("Academic Performance Chart") {
                if (examHistory.isEmpty()) {
                    EmptyHint("Academic performance chart populates once examination marks are entered.")
                } else {
                    val values = examHistory.reversed().map { it.third.toFloat() }
                    PerformanceLineChart(values = values)
                    Spacer(Modifier.height(10.dp))
                    examHistory.forEach { (title, scores, pct) ->
                        InfoLine(title, "${scores.first.toInt()} / ${scores.second.toInt()} (${"%.1f".format(pct)}%)")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                value,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    }
}

@Composable
fun PerformanceLineChart(values: List<Float>) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp).padding(8.dp)) {
        for (step in 1..3) {
            val y = size.height * (step / 4f)
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (values.isEmpty()) return@Canvas
        if (values.size == 1) {
            val y = size.height * (1f - (values[0] / 100f).coerceIn(0f, 1f))
            val cx = size.width / 2f
            drawLine(secondary.copy(alpha = 0.36f), Offset(0f, y), Offset(size.width, y), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(primary.copy(alpha = 0.28f), Offset(cx, y), Offset(cx, size.height), strokeWidth = 2f)
            drawCircle(secondary.copy(alpha = 0.24f), radius = 16f, center = Offset(cx, y))
            drawCircle(primary, radius = 8f, center = Offset(cx, y))
            return@Canvas
        }
        val path = Path()
        val stepX = size.width / (values.size - 1).coerceAtLeast(1)
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height * (1f - (v / 100f).coerceIn(0f, 1f))
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(primary, radius = 6f, center = Offset(x, y))
        }
        drawPath(path, color = secondary, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}
