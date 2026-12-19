package com.ignitescience.academy.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ignitescience.academy.data.curriculum.PunjabCurriculum
import com.ignitescience.academy.data.entity.StudentEntity
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassEmptyState
import com.ignitescience.academy.ui.components.LiquidGlassFab
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.LiquidGlassSearchBar
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.components.rememberSafeFileBitmap
import com.ignitescience.academy.ui.theme.CrimsonDanger
import com.ignitescience.academy.ui.theme.EmeraldSuccess
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalIsDarkTheme
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun StudentsScreen(
    state: AcademyUiState,
    viewModel: AcademyViewModel,
    onOpenProfile: (Long) -> Unit
) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Name") }
    var showForm by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var deletingStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val classes = remember(state.students) {
        listOf("All") + state.students.map { it.className }.distinct().sorted()
    }

    val filtered = remember(state.students, query, selectedClass, sortBy) {
        state.students
            .filter { s ->
                val q = query.trim().lowercase()
                val matchesQuery = q.isBlank() ||
                    s.fullName.lowercase().contains(q) ||
                    s.fatherName.lowercase().contains(q) ||
                    s.rollNumber.lowercase().contains(q) ||
                    s.studentCode.lowercase().contains(q)
                val matchesClass = selectedClass == "All" || s.className == selectedClass
                matchesQuery && matchesClass
            }
            .let { list ->
                when (sortBy) {
                    "Roll" -> list.sortedBy { it.rollNumber }
                    "Recent" -> list.sortedByDescending { it.admissionDate }
                    else -> list.sortedBy { it.fullName.lowercase() }
                }
            }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            LiquidGlassFab(
                onClick = {
                    editingStudent = null
                    showForm = true
                },
                label = strings.addStudent,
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
                .padding(horizontal = EmsDimens.ScreenPadding)
        ) {
            Spacer(Modifier.height(10.dp))
            LiquidGlassSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = strings.searchPlaceholder
            )
            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(classes) { cls ->
                    LiquidGlassChip(
                        selected = selectedClass == cls,
                        onClick = { selectedClass = cls },
                        label = cls
                    )
                }
                items(listOf("Name", "Roll", "Recent")) { mode ->
                    LiquidGlassChip(
                        selected = sortBy == mode,
                        onClick = { sortBy = mode },
                        label = "Sort: $mode"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = EmsDimens.BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassEmptyState(
                        icon = Icons.Rounded.Group,
                        message = "No matching students found. Tap Add Student to admit a student."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    items(filtered, key = { it.id }) { student ->
                        val statusColor = if (student.isActive) EmeraldSuccess else CrimsonDanger
                        LiquidGlassCard(
                            shape = RoundedCornerShape(18.dp),
                            accentTint = statusColor,
                            contentPadding = PaddingValues(14.dp),
                            onClick = { onOpenProfile(student.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudentAvatar(photoPath = student.photoPath, sizeDp = 50)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = student.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "S/D of ${student.fatherName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${student.className}${if (student.section.isNotBlank()) " (${student.section})" else ""} • ${student.studyGroup} • Roll #${student.rollNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (student.isActive) "Active" else "Inactive",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = statusColor
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LiquidGlassIconButton(
                                        icon = Icons.Rounded.Edit,
                                        contentDescription = strings.edit,
                                        onClick = {
                                            editingStudent = student
                                            showForm = true
                                        },
                                        tint = MaterialTheme.colorScheme.primary,
                                        containerTint = MaterialTheme.colorScheme.primary,
                                        size = 42.dp,
                                        iconSize = 18.dp
                                    )
                                    LiquidGlassIconButton(
                                        icon = Icons.Rounded.Delete,
                                        contentDescription = strings.delete,
                                        onClick = { deletingStudent = student },
                                        tint = MaterialTheme.colorScheme.error,
                                        containerTint = MaterialTheme.colorScheme.error,
                                        size = 42.dp,
                                        iconSize = 18.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        StudentFormDialog(
            initial = editingStudent,
            defaultFee = state.activeAcademy.defaultMonthlyFee,
            defaultDate = state.todayDate,
            currency = state.activeAcademy.currency,
            onDismiss = { showForm = false },
            onSave = { name, father, cls, section, studyGroup, roll, phone, parentPhone, admDate, fee, address, notes, photo, active ->
                viewModel.saveStudent(
                    existingId = editingStudent?.id ?: 0L,
                    fullName = name,
                    fatherName = father,
                    className = cls,
                    section = section,
                    studyGroup = studyGroup,
                    rollNumber = roll,
                    contact = phone,
                    parentContact = parentPhone,
                    admissionDate = admDate,
                    monthlyFeeText = fee,
                    address = address,
                    notes = notes,
                    photoPath = photo,
                    isActive = active,
                    onSuccess = { showForm = false }
                )
            }
        )
    }

    deletingStudent?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deletingStudent = null },
            title = strings.confirmDelete,
            confirmText = strings.delete,
            dismissText = strings.cancel,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteStudent(target)
                deletingStudent = null
            }
        ) {
            Text("Delete ${target.fullName} (${target.studentCode}) and all linked attendance, fee, and exam records?")
        }
    }
}

@Composable
fun StudentAvatar(photoPath: String?, sizeDp: Int) {
    val reqPx = (sizeDp * 3).coerceIn(128, 384)
    val bmp = rememberSafeFileBitmap(photoPath, maxSizePx = reqPx)
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Student Photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .border(1.2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size((sizeDp * 0.52f).dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentFormDialog(
    initial: StudentEntity?,
    defaultFee: Double,
    defaultDate: String,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (
        String, String, String, String, String, String, String, String, String, String, String, String, String?, Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var fatherName by remember { mutableStateOf(initial?.fatherName ?: "") }
    var className by remember { mutableStateOf(initial?.className ?: "Class 9") }
    var classDropdownExpanded by remember { mutableStateOf(false) }
    var section by remember { mutableStateOf(initial?.section ?: "") }
    var studyGroup by remember { mutableStateOf(initial?.studyGroup ?: "Science") }
    var rollNumber by remember { mutableStateOf(initial?.rollNumber ?: "") }
    var contact by remember { mutableStateOf(initial?.contactNumber ?: "") }
    var parentContact by remember { mutableStateOf(initial?.parentContactNumber ?: "") }
    var admissionDate by remember { mutableStateOf(initial?.admissionDate ?: defaultDate) }
    var monthlyFee by remember { mutableStateOf((initial?.monthlyFee ?: defaultFee).toInt().toString()) }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var photoPath by remember { mutableStateOf(initial?.photoPath) }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val dir = File(context.filesDir, "photos").apply { mkdirs() }
                val dest = File(dir, "student_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                photoPath = dest.absolutePath
            }
        }
    }

    val isDark = LocalIsDarkTheme.current
    val dialogSurfaceColor = if (isDark) Color(0xFF0E172C).copy(alpha = 0.98f) else Color(0xFFF9FBFF).copy(alpha = 0.99f)
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .heightIn(max = 720.dp)
                .imePadding(),
            shape = RoundedCornerShape(EmsDimens.CardRadiusLarge),
            color = dialogSurfaceColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                1.2.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.28f else 0.96f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                    )
                )
            ),
            tonalElevation = 10.dp
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (initial == null) "Student Registration" else "Edit Student Record",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (initial == null) "Complete admission details across sections" else "Code: ${initial.studentCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LiquidGlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onDismiss,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 40.dp
                    )
                }
                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FormSectionBlock(title = "1. Student Information") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StudentAvatar(photoPath = photoPath, sizeDp = 58)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LiquidGlassOutlinedButton(
                                    text = if (photoPath == null) "Upload Photo" else "Change Photo",
                                    icon = Icons.Rounded.PhotoCamera,
                                    minHeight = 44.dp,
                                    onClick = { picker.launch("image/*") }
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Active Enrollment Status", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = isActive, onCheckedChange = { isActive = it })
                        }
                    }

                    FormSectionBlock(title = "2. Personal Information") {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Student Full Name*") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = admissionDate,
                                onValueChange = { admissionDate = it },
                                label = { Text("Admission Date (YYYY-MM-DD)") },
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            LiquidGlassOutlinedButton(
                                text = "Today",
                                icon = Icons.Rounded.Today,
                                minHeight = 52.dp,
                                onClick = { admissionDate = defaultDate }
                            )
                        }
                    }

                    FormSectionBlock(title = "3. Parent / Guardian Information") {
                        OutlinedTextField(
                            value = fatherName,
                            onValueChange = { fatherName = it },
                            label = { Text("Father / Guardian Name*") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = parentContact,
                            onValueChange = { parentContact = it },
                            label = { Text("Parent WhatsApp / Mobile Number") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    FormSectionBlock(title = "4. Academic Information") {
                        ExposedDropdownMenuBox(
                            expanded = classDropdownExpanded,
                            onExpandedChange = { classDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = className,
                                onValueChange = { className = it },
                                label = { Text("Class / Grade*") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = classDropdownExpanded,
                                onDismissRequest = { classDropdownExpanded = false },
                                containerColor = if (isDark) Color(0xFF17233E) else Color.White
                            ) {
                                PunjabCurriculum.allSupportedClasses.forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text(cls, color = MaterialTheme.colorScheme.onSurface) },
                                        onClick = {
                                            className = cls
                                            classDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = section,
                                onValueChange = { section = it },
                                label = { Text("Section (e.g. A)") },
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = rollNumber,
                                onValueChange = { rollNumber = it },
                                label = { Text("Roll Number*") },
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text("Study Group", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PunjabCurriculum.studyGroups) { grp ->
                                LiquidGlassChip(
                                    selected = studyGroup == grp,
                                    onClick = { studyGroup = grp },
                                    label = grp
                                )
                            }
                        }
                    }

                    FormSectionBlock(title = "5. Contact Information") {
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it },
                            label = { Text("Student Phone / Contact") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Residential Address") },
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    FormSectionBlock(title = "6. Additional Information") {
                        OutlinedTextField(
                            value = monthlyFee,
                            onValueChange = { monthlyFee = it },
                            label = { Text("Monthly Tuition Fee ($currency)") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Remarks / Additional Notes") },
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassOutlinedButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        minHeight = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = if (initial == null) "Admit Student" else "Update Student",
                        onClick = {
                            onSave(
                                fullName,
                                fatherName,
                                className,
                                section,
                                studyGroup,
                                rollNumber,
                                contact,
                                parentContact,
                                admissionDate,
                                monthlyFee,
                                address,
                                notes,
                                photoPath,
                                isActive
                            )
                        },
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun FormSectionBlock(title: String, content: @Composable () -> Unit) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF1E293B).copy(alpha = 0.45f) else Color(0xFFF1F5FD).copy(alpha = 0.78f),
        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.10f) else Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
