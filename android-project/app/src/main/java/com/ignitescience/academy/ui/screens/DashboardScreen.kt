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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassSectionHeader
import com.ignitescience.academy.ui.navigation.AcademyLogoAvatar
import com.ignitescience.academy.ui.navigation.AcademyRoute
import com.ignitescience.academy.ui.theme.AmberWarning
import com.ignitescience.academy.ui.theme.CrimsonDanger
import com.ignitescience.academy.ui.theme.EmeraldSuccess
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalIsDarkTheme
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.ui.theme.parseComposeColor
import com.ignitescience.academy.viewmodel.AcademyUiState

@Composable
fun DashboardScreen(
    state: AcademyUiState,
    onNavigate: (String) -> Unit,
    onOpenStudent: (Long) -> Unit
) {
    val strings = LocalStrings.current
    val emsColors = LocalEmsColors.current
    val academy = state.activeAcademy
    val currency = academy.currency
    val primaryColor = parseComposeColor(academy.primaryColorHex, MaterialTheme.colorScheme.primary)
    val secondaryColor = parseComposeColor(academy.secondaryColorHex, MaterialTheme.colorScheme.secondary)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = EmsDimens.ScreenPadding,
            top = EmsDimens.ScreenPadding,
            end = EmsDimens.ScreenPadding,
            bottom = EmsDimens.BottomBarSafePadding
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val heroShape = RoundedCornerShape(EmsDimens.CardRadiusLarge)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, heroShape, ambientColor = primaryColor, spotColor = secondaryColor)
                    .clip(heroShape)
                    .background(Brush.linearGradient(listOf(primaryColor, secondaryColor)))
                    .border(1.25.dp, Color.White.copy(alpha = 0.45f), heroShape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(1.2.dp, Color.White.copy(alpha = 0.58f), RoundedCornerShape(18.dp))
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AcademyLogoAvatar(
                            logoPath = academy.logoPath,
                            contentDescription = academy.name,
                            sizeDp = 56
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.20f))
                                    .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "EMS v7.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                state.todayDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1
                            )
                        }
                        Text(
                            academy.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (academy.address.isNotBlank()) {
                            Text(
                                academy.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (academy.pdfHeaderNote.isNotBlank()) {
                            Text(
                                academy.pdfHeaderNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassSectionHeader(title = strings.quickActions)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        QuickActionButton(strings.addStudent, Icons.Rounded.Add, isPrimaryAccent = true) {
                            onNavigate(AcademyRoute.Students.route)
                        }
                    }
                    item {
                        QuickActionButton(strings.markAttendance, Icons.Rounded.CheckCircle) {
                            onNavigate(AcademyRoute.Attendance.route)
                        }
                    }
                    item {
                        QuickActionButton(strings.collectFee, Icons.Rounded.Payments) {
                            onNavigate(AcademyRoute.Fees.route)
                        }
                    }
                    item {
                        QuickActionButton(strings.studyPlanner, Icons.Rounded.EventNote) {
                            onNavigate(AcademyRoute.StudyPlanner.route)
                        }
                    }
                    item {
                        QuickActionButton(strings.curriculumSubjects, Icons.Rounded.AutoStories) {
                            onNavigate(AcademyRoute.ClassSubjects.route)
                        }
                    }
                    item {
                        QuickActionButton(strings.addNotice, Icons.Rounded.Campaign) {
                            onNavigate(AcademyRoute.Notices.route)
                        }
                    }
                    item {
                        QuickActionButton(strings.staffTeachers, Icons.Rounded.Badge) {
                            onNavigate(AcademyRoute.Staff.route)
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardStatCard(
                        title = strings.totalStudents,
                        value = "${state.students.size}",
                        sub = "${strings.activeStudents}: ${state.activeStudents.size}",
                        accent = primaryColor,
                        icon = Icons.Rounded.Group,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = strings.presentToday,
                        value = "${state.presentTodayCount}",
                        sub = "${strings.absentToday}: ${state.absentTodayCount}",
                        accent = emsColors.success,
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardStatCard(
                        title = strings.monthlyCollection,
                        value = "$currency ${state.monthlyCollectionAmount.toInt()}",
                        sub = state.currentMonth,
                        accent = secondaryColor,
                        icon = Icons.Rounded.Payments,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = strings.pendingFees,
                        value = "$currency ${state.pendingFeesTotal.toInt()}",
                        sub = state.currentMonth,
                        accent = if (state.pendingFeesTotal > 0) emsColors.danger else emsColors.success,
                        icon = Icons.Rounded.PendingActions,
                        modifier = Modifier.weight(1f)
                    )
                }
                LiquidGlassCard(
                    shape = RoundedCornerShape(18.dp),
                    accentTint = primaryColor,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    onClick = { onNavigate(AcademyRoute.Staff.route) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(primaryColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Badge, null, tint = primaryColor, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                strings.staffTeachers,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${strings.totalStaff}: ${state.staffMembers.size} • ${strings.activeTeachers}: ${state.activeStaffCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            "$currency ${state.totalMonthlyPayroll.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = strings.upcomingStudyTasks) {
                val pendingTasks = state.studyPlans.filter { !it.isCompleted }.take(4)
                if (pendingTasks.isEmpty()) {
                    EmptyHint("No pending study plans (${state.completedStudyTasksCount} completed). Add plans from Study Planner.")
                } else {
                    pendingTasks.forEachIndexed { idx, task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigate(AcademyRoute.StudyPlanner.route) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.EventNote, null, tint = primaryColor, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${task.className} • ${task.subjectName} • Due ${task.deadline}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(task.priority.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = secondaryColor)
                        }
                        if (idx < pendingTasks.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = strings.recentAdmissions) {
                val recent = state.students.sortedByDescending { it.createdAt }.take(4)
                if (recent.isEmpty()) {
                    EmptyHint("No students admitted yet. Add your first student from the Students tab.")
                } else {
                    recent.forEachIndexed { idx, s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenStudent(s.id) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.fullName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${s.className} • Roll #${s.rollNumber} • ${s.admissionDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                s.studentCode,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (idx < recent.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = strings.upcomingTests) {
                val upcoming = state.exams.filter { it.isUpcoming || it.examDate >= state.todayDate }.take(4)
                if (upcoming.isEmpty()) {
                    EmptyHint("No upcoming tests scheduled.")
                } else {
                    upcoming.forEachIndexed { idx, exam ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Quiz, null, tint = secondaryColor, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${exam.title} (${exam.examType.displayName})",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${exam.className} • ${exam.examDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < upcoming.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = strings.topPerformers) {
                if (state.topPerformers.isEmpty()) {
                    EmptyHint("Top performers appear automatically after examination marks are recorded.")
                } else {
                    state.topPerformers.forEachIndexed { idx, top ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenStudent(top.student.id) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = AmberWarning, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("#${idx + 1}  ${top.student.fullName}", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    top.student.className,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${"%.1f".format(top.averagePct)}%",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (idx < state.topPerformers.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = strings.latestNotices) {
                if (state.notices.isEmpty()) {
                    EmptyHint("No notices published yet.")
                } else {
                    val items = state.notices.take(3)
                    items.forEachIndexed { idx, notice ->
                        Column(modifier = Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${notice.title}  •  ${notice.category.name}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                notice.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (idx < items.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    isPrimaryAccent: Boolean = false,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    if (isPrimaryAccent) {
        val gradient = if (isDark) listOf(Color(0xFF2563EB), Color(0xFF4F46E5)) else listOf(Color(0xFF1D4ED8), Color(0xFF4338CA))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(44.dp)
                .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = Color(0xFF2563EB))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(gradient))
                .border(1.2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp)
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        LiquidGlassChip(
            selected = false,
            onClick = onClick,
            label = label,
            leadingIcon = icon,
            modifier = Modifier.height(44.dp)
        )
    }
}

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        accentTint = accent,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier.size(30.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    LiquidGlassCard(
        shape = RoundedCornerShape(EmsDimens.CardRadius),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
