package com.ignitescience.academy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.entity.AttendanceStatus
import com.ignitescience.academy.data.entity.StaffAttendanceEntity
import com.ignitescience.academy.data.entity.StaffEntity
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassFab
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.LiquidGlassScaffold
import com.ignitescience.academy.ui.components.LiquidGlassSearchBar
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.theme.AmberWarning
import com.ignitescience.academy.ui.theme.CrimsonDanger
import com.ignitescience.academy.ui.theme.EmeraldSuccess
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalIsDarkTheme
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel

private val qualificationPresets = listOf("M.Phil", "MSc", "BS", "DVM", "B.Ed", "MA")
private val designationPresets = listOf(
    "Principal",
    "Senior Subject Specialist",
    "Lecturer",
    "Teacher",
    "Coordinator",
    "Admin Staff"
)
private val salaryTypePresets = listOf("Fixed Monthly", "Per Lecture", "Percentage Share")
private val staffStatusPresets = listOf("Active", "On Leave", "Inactive")

private data class DepartmentPayrollBucket(
    val department: String,
    val totalSalary: Double,
    val staffCount: Int,
    val color: Color
)

@Composable
fun StaffScreen(
    state: AcademyUiState,
    viewModel: AcademyViewModel
) {
    val strings = LocalStrings.current
    val emsColors = LocalEmsColors.current
    val academy = state.activeAcademy
    var query by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("All") }
    var viewingStaff by remember { mutableStateOf<StaffEntity?>(null) }
    var editingStaff by remember { mutableStateOf<StaffEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deletingStaff by remember { mutableStateOf<StaffEntity?>(null) }
    var attendanceTarget by remember { mutableStateOf<StaffEntity?>(null) }

    val todayAttendanceByStaffId = remember(state.staffAttendance, state.todayDate) {
        state.staffAttendance
            .filter { it.date == state.todayDate }
            .associateBy { it.staffId }
    }

    val payrollByDepartment = remember(state.staffMembers) {
        val palette = listOf(
            Color(0xFF2563EB),
            Color(0xFF7C3AED),
            Color(0xFF0D9488),
            Color(0xFFD97706),
            Color(0xFFDB2777),
            Color(0xFF0284C7)
        )
        state.staffMembers
            .filter { !it.status.equals("Inactive", ignoreCase = true) }
            .groupBy { s ->
                s.designation.trim().ifBlank { s.specialization.trim() }.ifBlank { "General" }
            }
            .entries
            .mapIndexed { idx, (dept, members) ->
                DepartmentPayrollBucket(
                    department = dept,
                    totalSalary = members.sumOf { it.monthlySalary },
                    staffCount = members.size,
                    color = palette[idx % palette.size]
                )
            }
            .filter { it.totalSalary > 0.0 || it.staffCount > 0 }
            .sortedByDescending { it.totalSalary }
    }

    val filteredStaff = remember(state.staffMembers, query, selectedStatus) {
        val q = query.trim().lowercase()
        state.staffMembers.filter { s ->
            val matchesStatus = selectedStatus == "All" || s.status.equals(selectedStatus, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                s.name.lowercase().contains(q) ||
                s.assignedSubjects.lowercase().contains(q) ||
                s.assignedClasses.lowercase().contains(q) ||
                s.cnic.lowercase().contains(q) ||
                s.phoneNumber.lowercase().contains(q) ||
                s.whatsappNumber.lowercase().contains(q) ||
                s.designation.lowercase().contains(q) ||
                s.qualification.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    LiquidGlassScaffold(
        drawBackground = false,
        floatingActionButton = {
            LiquidGlassFab(
                onClick = {
                    editingStaff = null
                    showForm = true
                },
                label = strings.addStaff,
                contentDescription = strings.addStaff,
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

            // Summary Header Card
            LiquidGlassCard(
                shape = RoundedCornerShape(EmsDimens.CardRadius),
                accentTint = MaterialTheme.colorScheme.primary,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StaffStatPill(
                        label = strings.totalStaff,
                        value = "${state.staffMembers.size}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StaffStatPill(
                        label = strings.activeTeachers,
                        value = "${state.activeStaffCount}",
                        accent = emsColors.success,
                        modifier = Modifier.weight(1f)
                    )
                    StaffStatPill(
                        label = strings.monthlyPayroll,
                        value = "${academy.currency} ${state.totalMonthlyPayroll.toInt()}",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1.25f)
                    )
                }
            }

            // Monthly Payroll Distribution by Department Summary Card
            DepartmentPayrollSummaryCard(
                title = strings.payrollByDepartment,
                emptyHint = strings.noPayrollData,
                currency = academy.currency,
                buckets = payrollByDepartment
            )

            // Search Field
            LiquidGlassSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = strings.searchStaffPlaceholder
            )

            // Status Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filterOptions = listOf(
                    "All" to strings.allFilter,
                    "Active" to strings.activeStatus,
                    "On Leave" to strings.onLeaveStatus,
                    "Inactive" to strings.inactiveStatus
                )
                items(filterOptions) { (key, label) ->
                    val count = if (key == "All") {
                        state.staffMembers.size
                    } else {
                        state.staffMembers.count { it.status.equals(key, ignoreCase = true) }
                    }
                    LiquidGlassChip(
                        selected = selectedStatus == key,
                        onClick = { selectedStatus = key },
                        label = "$label ($count)",
                        selectedAccent = statusColorFor(key)
                    )
                }
            }

            if (filteredStaff.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = EmsDimens.BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Badge,
                        message = if (state.staffMembers.isEmpty()) strings.noStaffHint
                        else "No staff members match the current search or filter."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    items(filteredStaff, key = { it.id }) { staff ->
                        val todayAttendance = todayAttendanceByStaffId[staff.id]
                        StaffMemberCard(
                            staff = staff,
                            todayAttendance = todayAttendance,
                            currency = academy.currency,
                            onViewBiodata = { viewingStaff = staff },
                            onMarkAttendance = { attendanceTarget = staff },
                            onCall = {
                                viewModel.dialStaffPhone(staff.phoneNumber.ifBlank { staff.whatsappNumber })
                            },
                            onWhatsApp = { viewModel.openStaffWhatsApp(staff) },
                            onExportPdf = { viewModel.exportStaffBiodataPdf(staff) },
                            onEdit = {
                                editingStaff = staff
                                showForm = true
                            },
                            onDelete = { deletingStaff = staff }
                        )
                    }
                }
            }
        }
    }

    attendanceTarget?.let { staff ->
        StaffAttendanceDialog(
            staff = staff,
            defaultDate = state.todayDate,
            allStaffAttendance = state.staffAttendance,
            onDismiss = { attendanceTarget = null },
            onSave = { date, status, remarks ->
                viewModel.markStaffAttendance(
                    staff = staff,
                    date = date,
                    status = status,
                    remarks = remarks,
                    onSuccess = { attendanceTarget = null }
                )
            }
        )
    }

    viewingStaff?.let { staff ->
        StaffBiodataDetailDialog(
            staff = staff,
            currency = academy.currency,
            onDismiss = { viewingStaff = null },
            onCall = { viewModel.dialStaffPhone(staff.phoneNumber.ifBlank { staff.whatsappNumber }) },
            onWhatsApp = { viewModel.openStaffWhatsApp(staff) },
            onExportPdf = { viewModel.exportStaffBiodataPdf(staff) },
            onEdit = {
                viewingStaff = null
                editingStaff = staff
                showForm = true
            }
        )
    }

    if (showForm) {
        StaffBiodataFormDialog(
            initial = editingStaff,
            defaultJoiningDate = state.todayDate,
            currency = academy.currency,
            onDismiss = { showForm = false },
            onSave = { form ->
                viewModel.saveStaffBiodata(
                    existingId = editingStaff?.id ?: 0L,
                    name = form.name,
                    fatherOrHusbandName = form.fatherOrHusbandName,
                    cnic = form.cnic,
                    phoneNumber = form.phoneNumber,
                    whatsappNumber = form.whatsappNumber,
                    email = form.email,
                    address = form.address,
                    qualification = form.qualification,
                    specialization = form.specialization,
                    designation = form.designation,
                    assignedSubjects = form.assignedSubjects,
                    assignedClasses = form.assignedClasses,
                    joiningDate = form.joiningDate,
                    monthlySalaryText = form.monthlySalaryText,
                    salaryType = form.salaryType,
                    status = form.status,
                    notes = form.notes,
                    onSuccess = { showForm = false }
                )
            }
        )
    }

    deletingStaff?.let { staff ->
        LiquidGlassDialog(
            onDismissRequest = { deletingStaff = null },
            title = strings.confirmDelete,
            subtitle = staff.name,
            confirmText = strings.delete,
            dismissText = strings.cancel,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteStaffBiodata(staff)
                deletingStaff = null
            }
        ) {
            Text(
                text = strings.confirmDeleteStaff,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun DepartmentPayrollSummaryCard(
    title: String,
    emptyHint: String,
    currency: String,
    buckets: List<DepartmentPayrollBucket>
) {
    val isDark = LocalIsDarkTheme.current
    val gridColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFCBD5E1).copy(alpha = 0.7f)
    val maxSalary = remember(buckets) {
        (buckets.maxOfOrNull { it.totalSalary } ?: 0.0).coerceAtLeast(1.0)
    }
    val topBuckets = remember(buckets) { buckets.take(6) }

    LiquidGlassCard(
        shape = RoundedCornerShape(EmsDimens.CardRadius),
        accentTint = MaterialTheme.colorScheme.secondary,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (buckets.isNotEmpty()) {
                    Text(
                        text = "$currency ${buckets.sumOf { it.totalSalary }.toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (topBuckets.isEmpty() || topBuckets.all { it.totalSalary <= 0.0 }) {
                EmptyHint(emptyHint)
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val chartHeight = size.height
                    val chartWidth = size.width
                    for (step in 1..3) {
                        val y = chartHeight * (step / 4f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1f
                        )
                    }

                    val slotWidth = chartWidth / topBuckets.size.coerceAtLeast(1)
                    val barWidth = (slotWidth * 0.56f).coerceIn(14.dp.toPx(), 42.dp.toPx())
                    topBuckets.forEachIndexed { idx, bucket ->
                        val ratio = (bucket.totalSalary / maxSalary).toFloat().coerceIn(0.06f, 1f)
                        val barHeight = (chartHeight - 6.dp.toPx()) * ratio
                        val left = (idx * slotWidth) + ((slotWidth - barWidth) / 2f)
                        val top = chartHeight - barHeight
                        drawRoundRect(
                            color = bucket.color,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    topBuckets.forEach { bucket ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = bucket.department,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${bucket.totalSalary.toInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = bucket.color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = if (isDark) 0.18f else 0.10f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffMemberCard(
    staff: StaffEntity,
    todayAttendance: StaffAttendanceEntity?,
    currency: String,
    onViewBiodata: () -> Unit,
    onMarkAttendance: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onExportPdf: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val statusColor = statusColorFor(staff.status)
    val initials = staff.name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "ST" }

    LiquidGlassCard(
        shape = RoundedCornerShape(EmsDimens.CardRadius),
        accentTint = statusColor,
        contentPadding = PaddingValues(14.dp),
        onClick = onViewBiodata
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = staff.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        StatusBadgePill(label = localizedStatusLabel(staff.status, strings), color = statusColor)
                    }
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (staff.designation.isNotBlank()) {
                            MetaTagPill(
                                text = staff.designation,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (staff.qualification.isNotBlank()) {
                            MetaTagPill(
                                text = staff.qualification,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (todayAttendance != null) {
                            val attColor = attendanceStatusColor(todayAttendance.status)
                            MetaTagPill(
                                text = localizedAttendanceLabel(todayAttendance.status, strings),
                                color = attColor
                            )
                        }
                    }
                }
            }

            if (staff.assignedSubjects.isNotBlank() || staff.assignedClasses.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    val subjectLine = buildString {
                        if (staff.assignedSubjects.isNotBlank()) append(staff.assignedSubjects)
                        if (staff.assignedClasses.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(staff.assignedClasses)
                        }
                    }
                    Text(
                        text = subjectLine,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.Call,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = staff.phoneNumber.ifBlank { staff.whatsappNumber }.ifBlank { "No contact" },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$currency ${staff.monthlySalary.toInt()} (${staff.salaryType})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            LiquidGlassButton(
                text = if (todayAttendance != null) {
                    "${strings.markStaffAttendance} (${localizedAttendanceLabel(todayAttendance.status, strings)})"
                } else {
                    strings.markStaffAttendance
                },
                icon = Icons.Rounded.CheckCircle,
                onClick = onMarkAttendance,
                gradientColors = when (todayAttendance?.status) {
                    AttendanceStatus.PRESENT -> listOf(EmeraldSuccess, Color(0xFF15803D))
                    AttendanceStatus.ABSENT -> listOf(CrimsonDanger, Color(0xFFB91C1C))
                    AttendanceStatus.LEAVE -> listOf(AmberWarning, Color(0xFFB45309))
                    null -> null
                },
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassOutlinedButton(
                    text = strings.callAction,
                    icon = Icons.Rounded.Call,
                    accentColor = EmeraldSuccess,
                    minHeight = EmsDimens.CompactButtonHeight,
                    onClick = onCall,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassOutlinedButton(
                    text = strings.whatsAppAction,
                    icon = Icons.Rounded.Sms,
                    accentColor = Color(0xFF16A34A),
                    minHeight = EmsDimens.CompactButtonHeight,
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1.15f)
                )
                LiquidGlassOutlinedButton(
                    text = "PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    accentColor = MaterialTheme.colorScheme.primary,
                    minHeight = EmsDimens.CompactButtonHeight,
                    onClick = onExportPdf,
                    modifier = Modifier.weight(0.9f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassOutlinedButton(
                    text = strings.viewBiodata,
                    icon = Icons.Rounded.Visibility,
                    accentColor = MaterialTheme.colorScheme.primary,
                    minHeight = EmsDimens.CompactButtonHeight,
                    onClick = onViewBiodata,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassIconButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = strings.edit,
                    onClick = onEdit,
                    tint = MaterialTheme.colorScheme.onSurface,
                    size = 42.dp,
                    iconSize = 18.dp
                )
                LiquidGlassIconButton(
                    icon = Icons.Rounded.Delete,
                    contentDescription = strings.delete,
                    onClick = onDelete,
                    tint = CrimsonDanger,
                    containerTint = CrimsonDanger,
                    size = 42.dp,
                    iconSize = 18.dp
                )
            }
        }
    }
}

@Composable
private fun StaffAttendanceDialog(
    staff: StaffEntity,
    defaultDate: String,
    allStaffAttendance: List<StaffAttendanceEntity>,
    onDismiss: () -> Unit,
    onSave: (date: String, status: AttendanceStatus, remarks: String) -> Unit
) {
    val strings = LocalStrings.current
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()
    var date by remember(staff.id) { mutableStateOf(defaultDate) }
    val existingForDate = remember(allStaffAttendance, staff.id, date) {
        allStaffAttendance.firstOrNull { it.staffId == staff.id && it.date == date.trim() }
    }
    var status by remember(existingForDate?.id, date) {
        mutableStateOf(existingForDate?.status ?: AttendanceStatus.PRESENT)
    }
    var remarks by remember(existingForDate?.id, date) {
        mutableStateOf(existingForDate?.remarks ?: "")
    }

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = strings.markStaffAttendance,
        subtitle = "${staff.name} • ${staff.designation}",
        confirmText = strings.save,
        dismissText = strings.cancel,
        onConfirm = { onSave(date, status, remarks) }
    ) {
        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text(strings.attendanceDateLabel) },
            singleLine = true,
            shape = fieldShape,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = strings.statusLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AttendanceStatus.entries.forEach { option ->
                LiquidGlassChip(
                    selected = status == option,
                    onClick = { status = option },
                    label = localizedAttendanceLabel(option, strings),
                    selectedAccent = attendanceStatusColor(option),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        OutlinedTextField(
            value = remarks,
            onValueChange = { remarks = it },
            label = { Text(strings.attendanceRemarksLabel) },
            maxLines = 2,
            shape = fieldShape,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MetaTagPill(text: String, color: Color) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = if (isDark) 0.24f else 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatusBadgePill(label: String, color: Color) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = if (isDark) 0.25f else 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun StaffBiodataDetailDialog(
    staff: StaffEntity,
    currency: String,
    onDismiss: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onExportPdf: () -> Unit,
    onEdit: () -> Unit
) {
    val strings = LocalStrings.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = staff.name,
        subtitle = "${staff.designation.ifBlank { "Teacher" }} • ${localizedStatusLabel(staff.status, strings)}"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassButton(
                    text = strings.callAction,
                    icon = Icons.Rounded.Call,
                    onClick = onCall,
                    gradientColors = listOf(EmeraldSuccess, Color(0xFF15803D)),
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassButton(
                    text = strings.whatsAppAction,
                    icon = Icons.Rounded.Sms,
                    onClick = onWhatsApp,
                    gradientColors = listOf(Color(0xFF0D9488), Color(0xFF16A34A)),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassOutlinedButton(
                    text = strings.exportBiodataPdf,
                    icon = Icons.Rounded.PictureAsPdf,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassOutlinedButton(
                    text = strings.edit,
                    icon = Icons.Rounded.Edit,
                    onClick = onEdit,
                    modifier = Modifier.weight(0.75f)
                )
            }

            HorizontalDivider()

            BiodataFieldRow("Full Name / پورا نام", staff.name)
            BiodataFieldRow("Father / Husband Name — والد / شوہر کا نام", staff.fatherOrHusbandName)
            BiodataFieldRow("CNIC — شناختی کارڈ نمبر", staff.cnic)
            BiodataFieldRow("Phone Number — فون نمبر", staff.phoneNumber)
            BiodataFieldRow("WhatsApp — واٹس ایپ نمبر", staff.whatsappNumber)
            BiodataFieldRow("Email — ای میل", staff.email)
            BiodataFieldRow("Address — پتہ", staff.address)

            HorizontalDivider()

            BiodataFieldRow("Qualification — تعلیمی قابلیت", staff.qualification)
            BiodataFieldRow("Specialization — تخصص / مضمون", staff.specialization)
            BiodataFieldRow("Designation — عہدہ", staff.designation)
            BiodataFieldRow("Assigned Subjects — تفویض کردہ مضامین", staff.assignedSubjects)
            BiodataFieldRow("Assigned Classes — تفویض کردہ کلاسز", staff.assignedClasses)

            HorizontalDivider()

            BiodataFieldRow("Joining Date — شمولیت کی تاریخ", staff.joiningDate)
            BiodataFieldRow("Monthly Salary — ماہانہ تنخواہ", "$currency ${staff.monthlySalary.toInt()}")
            BiodataFieldRow("Salary Type — تنخواہ کی قسم", staff.salaryType)
            BiodataFieldRow("Status — حیثیت", staff.status)
            BiodataFieldRow("Notes — نوٹس / ریمارکس", staff.notes)
        }
    }
}

@Composable
private fun BiodataFieldRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private data class StaffFormPayload(
    val name: String,
    val fatherOrHusbandName: String,
    val cnic: String,
    val phoneNumber: String,
    val whatsappNumber: String,
    val email: String,
    val address: String,
    val qualification: String,
    val specialization: String,
    val designation: String,
    val assignedSubjects: String,
    val assignedClasses: String,
    val joiningDate: String,
    val monthlySalaryText: String,
    val salaryType: String,
    val status: String,
    val notes: String
)

@Composable
private fun StaffBiodataFormDialog(
    initial: StaffEntity?,
    defaultJoiningDate: String,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (StaffFormPayload) -> Unit
) {
    val strings = LocalStrings.current
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var fatherOrHusbandName by remember(initial) { mutableStateOf(initial?.fatherOrHusbandName ?: "") }
    var cnic by remember(initial) { mutableStateOf(initial?.cnic ?: "") }
    var phoneNumber by remember(initial) { mutableStateOf(initial?.phoneNumber ?: "") }
    var whatsappNumber by remember(initial) { mutableStateOf(initial?.whatsappNumber ?: "") }
    var email by remember(initial) { mutableStateOf(initial?.email ?: "") }
    var address by remember(initial) { mutableStateOf(initial?.address ?: "") }
    var qualification by remember(initial) { mutableStateOf(initial?.qualification ?: "M.Phil") }
    var specialization by remember(initial) { mutableStateOf(initial?.specialization ?: "") }
    var designation by remember(initial) { mutableStateOf(initial?.designation ?: "Teacher") }
    var assignedSubjects by remember(initial) { mutableStateOf(initial?.assignedSubjects ?: "") }
    var assignedClasses by remember(initial) { mutableStateOf(initial?.assignedClasses ?: "") }
    var joiningDate by remember(initial) { mutableStateOf(initial?.joiningDate?.ifBlank { defaultJoiningDate } ?: defaultJoiningDate) }
    var monthlySalaryText by remember(initial) {
        mutableStateOf(
            if (initial == null || initial.monthlySalary <= 0.0) ""
            else initial.monthlySalary.toInt().toString()
        )
    }
    var salaryType by remember(initial) { mutableStateOf(initial?.salaryType?.ifBlank { "Fixed Monthly" } ?: "Fixed Monthly") }
    var status by remember(initial) { mutableStateOf(initial?.status?.ifBlank { "Active" } ?: "Active") }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = if (initial == null) strings.addStaff else strings.editStaff,
        subtitle = strings.staffBiodata,
        confirmText = strings.save,
        dismissText = strings.cancel,
        onConfirm = {
            onSave(
                StaffFormPayload(
                    name = name,
                    fatherOrHusbandName = fatherOrHusbandName,
                    cnic = cnic,
                    phoneNumber = phoneNumber,
                    whatsappNumber = whatsappNumber,
                    email = email,
                    address = address,
                    qualification = qualification,
                    specialization = specialization,
                    designation = designation,
                    assignedSubjects = assignedSubjects,
                    assignedClasses = assignedClasses,
                    joiningDate = joiningDate,
                    monthlySalaryText = monthlySalaryText,
                    salaryType = salaryType,
                    status = status,
                    notes = notes
                )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name *") },
                leadingIcon = { Icon(Icons.Rounded.Person, null) },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fatherOrHusbandName,
                onValueChange = { fatherOrHusbandName = it },
                label = { Text(strings.fatherOrHusbandName) },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = cnic,
                onValueChange = { cnic = it },
                label = { Text("${strings.cnicLabel} (e.g. 35202-1234567-1)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text(strings.phoneNumber) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    label = { Text(strings.whatsappNumber) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(strings.emailLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(strings.addressLabel) },
                maxLines = 2,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Text(strings.qualification, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(qualificationPresets) { preset ->
                    LiquidGlassChip(
                        selected = qualification.equals(preset, ignoreCase = true),
                        onClick = { qualification = preset },
                        label = preset
                    )
                }
            }
            OutlinedTextField(
                value = qualification,
                onValueChange = { qualification = it },
                label = { Text(strings.qualification) },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = specialization,
                onValueChange = { specialization = it },
                label = { Text("${strings.specialization} (e.g. Physics, Mathematics)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Text(strings.designation, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(designationPresets) { preset ->
                    LiquidGlassChip(
                        selected = designation.equals(preset, ignoreCase = true),
                        onClick = { designation = preset },
                        label = preset
                    )
                }
            }
            OutlinedTextField(
                value = designation,
                onValueChange = { designation = it },
                label = { Text(strings.designation) },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = assignedSubjects,
                onValueChange = { assignedSubjects = it },
                label = { Text("${strings.assignedSubjects} (comma-separated)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = assignedClasses,
                onValueChange = { assignedClasses = it },
                label = { Text("${strings.assignedClasses} (e.g. Class 9, Class 10, ICS)") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = joiningDate,
                    onValueChange = { joiningDate = it },
                    label = { Text("${strings.joiningDate} (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = monthlySalaryText,
                    onValueChange = { monthlySalaryText = it },
                    label = { Text("${strings.monthlySalary} ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(strings.salaryType, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(salaryTypePresets) { preset ->
                    LiquidGlassChip(
                        selected = salaryType == preset,
                        onClick = { salaryType = preset },
                        label = preset
                    )
                }
            }

            Text(strings.statusLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(staffStatusPresets) { preset ->
                    LiquidGlassChip(
                        selected = status == preset,
                        onClick = { status = preset },
                        label = localizedStatusLabel(preset, strings),
                        selectedAccent = statusColorFor(preset)
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notesLabel) },
                maxLines = 3,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun statusColorFor(status: String): Color = when {
    status.equals("Active", ignoreCase = true) -> EmeraldSuccess
    status.equals("On Leave", ignoreCase = true) -> AmberWarning
    status.equals("Inactive", ignoreCase = true) -> CrimsonDanger
    else -> Color(0xFF2563EB)
}

private fun attendanceStatusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> EmeraldSuccess
    AttendanceStatus.ABSENT -> CrimsonDanger
    AttendanceStatus.LEAVE -> AmberWarning
}

private fun localizedAttendanceLabel(
    status: AttendanceStatus,
    strings: com.ignitescience.academy.ui.theme.AppStrings
): String = when (status) {
    AttendanceStatus.PRESENT -> strings.present
    AttendanceStatus.ABSENT -> strings.absent
    AttendanceStatus.LEAVE -> strings.leave
}

private fun localizedStatusLabel(
    status: String,
    strings: com.ignitescience.academy.ui.theme.AppStrings
): String = when {
    status.equals("Active", ignoreCase = true) -> strings.activeStatus
    status.equals("On Leave", ignoreCase = true) -> strings.onLeaveStatus
    status.equals("Inactive", ignoreCase = true) -> strings.inactiveStatus
    else -> status
}
