package com.ignitescience.academy.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ignitescience.academy.data.entity.AcademyProfileEntity
import com.ignitescience.academy.data.entity.UserRole
import com.ignitescience.academy.data.security.BiometricAuthHelper
import com.ignitescience.academy.data.security.BiometricCapability
import com.ignitescience.academy.ui.components.LiquidGlassAddIconButton
import com.ignitescience.academy.ui.components.LiquidGlassButton
import com.ignitescience.academy.ui.components.LiquidGlassCard
import com.ignitescience.academy.ui.components.LiquidGlassChip
import com.ignitescience.academy.ui.components.LiquidGlassDialog
import com.ignitescience.academy.ui.components.LiquidGlassIconButton
import com.ignitescience.academy.ui.components.LiquidGlassOutlinedButton
import com.ignitescience.academy.ui.components.liquidGlassTextFieldColors
import com.ignitescience.academy.ui.navigation.AcademyLogoAvatar
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalStrings
import com.ignitescience.academy.viewmodel.AcademyUiState
import com.ignitescience.academy.viewmodel.AcademyViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun SettingsScreen(
    state: AcademyUiState,
    viewModel: AcademyViewModel,
    onOpenAbout: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val emsColors = LocalEmsColors.current
    val active = state.activeAcademy
    val fieldShape = RoundedCornerShape(EmsDimens.ControlRadius)
    val fieldColors = liquidGlassTextFieldColors()

    var academyName by remember(active.id, active.name) { mutableStateOf(active.name) }
    var contact by remember(active.id, active.contactNumber) { mutableStateOf(active.contactNumber) }
    var whatsapp by remember(active.id, active.whatsappNumber) { mutableStateOf(active.whatsappNumber) }
    var address by remember(active.id, active.address) { mutableStateOf(active.address) }
    var pdfNote by remember(active.id, active.pdfHeaderNote) { mutableStateOf(active.pdfHeaderNote) }
    var primaryHex by remember(active.id, active.primaryColorHex) { mutableStateOf(active.primaryColorHex) }
    var secondaryHex by remember(active.id, active.secondaryColorHex) { mutableStateOf(active.secondaryColorHex) }
    var logoPath by remember(active.id, active.logoPath) { mutableStateOf(active.logoPath) }
    var profileImagePath by remember(active.id, active.profileImagePath) { mutableStateOf(active.profileImagePath) }
    var currency by remember(active.id, active.currency) { mutableStateOf(active.currency) }
    var defaultFee by remember(active.id, active.defaultMonthlyFee) { mutableStateOf(active.defaultMonthlyFee.toInt().toString()) }
    var passingPct by remember(active.id, active.passingPercentage) { mutableStateOf(active.passingPercentage.toInt().toString()) }
    var gradeAPlus by remember(active.id, active.gradeAPlusThreshold) { mutableStateOf(active.gradeAPlusThreshold.toInt().toString()) }
    var gradeA by remember(active.id, active.gradeAThreshold) { mutableStateOf(active.gradeAThreshold.toInt().toString()) }
    var gradeB by remember(active.id, active.gradeBThreshold) { mutableStateOf(active.gradeBThreshold.toInt().toString()) }
    var gradeC by remember(active.id, active.gradeCThreshold) { mutableStateOf(active.gradeCThreshold.toInt().toString()) }
    var gradeD by remember(active.id, active.gradeDThreshold) { mutableStateOf(active.gradeDThreshold.toInt().toString()) }

    var timeoutMins by remember(state.settings.sessionTimeoutMinutes) { mutableStateOf(state.settings.sessionTimeoutMinutes.toString()) }
    var language by remember(state.settings.language) { mutableStateOf(state.settings.language) }
    var darkMode by remember(state.settings.isDarkMode) { mutableStateOf(state.settings.isDarkMode) }

    val biometricCapability = remember(context) { BiometricAuthHelper.checkCapability(context) }
    val biometricStatusText = remember(biometricCapability) { BiometricAuthHelper.statusDescription(biometricCapability) }

    var showChangePin by remember { mutableStateOf(false) }
    var showRecoveryQuestionDialog by remember { mutableStateOf(false) }
    var showRegenerateKeyDialog by remember { mutableStateOf(false) }
    var showNewAcademy by remember { mutableStateOf(false) }
    var showAddStaff by remember { mutableStateOf(false) }
    var deletingAcademy by remember { mutableStateOf<AcademyProfileEntity?>(null) }
    val clipboard = LocalClipboardManager.current

    fun copyPickedImage(uri: Uri, prefix: String): String? = runCatching {
        val dir = File(context.filesDir, "branding").apply { mkdirs() }
        val dest = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { output -> input.copyTo(output) }
        }
        dest.absolutePath
    }.getOrNull()

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) logoPath = copyPickedImage(uri, "logo")
    }
    val profilePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) profileImagePath = copyPickedImage(uri, "profile")
    }

    val restorePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null && bytes.isNotEmpty()) {
                viewModel.inspectBackupBytes(bytes)
            }
        }
    }

    val colorPresets = listOf(
        "Royal Blue / Purple" to ("#1D4ED8" to "#6D28D9"),
        "Emerald / Teal" to ("#047857" to "#0F766E"),
        "Indigo / Rose" to ("#4338CA" to "#BE123C"),
        "Amber / Slate" to ("#B45309" to "#1E293B")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = EmsDimens.ScreenPadding,
            top = EmsDimens.ScreenPadding,
            end = EmsDimens.ScreenPadding,
            bottom = EmsDimens.BottomBarSafePadding
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Institution Profile & Logo
        item {
            SectionCard(strings.brandingSettings) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        strings.academyProfiles,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.academyProfiles, key = { it.id }) { prof ->
                            LiquidGlassChip(
                                selected = prof.id == active.id,
                                onClick = { viewModel.switchAcademy(prof.id) },
                                label = prof.name
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassAddIconButton(
                            onClick = { showNewAcademy = true },
                            contentDescription = "New Institution"
                        )
                        LiquidGlassOutlinedButton(
                            text = "New Institution",
                            minHeight = 44.dp,
                            onClick = { showNewAcademy = true }
                        )
                        if (state.academyProfiles.size > 1) {
                            Spacer(Modifier.weight(1f))
                            LiquidGlassIconButton(
                                icon = Icons.Rounded.Delete,
                                contentDescription = strings.delete,
                                onClick = { deletingAcademy = active },
                                tint = MaterialTheme.colorScheme.error,
                                containerTint = MaterialTheme.colorScheme.error,
                                size = 42.dp,
                                iconSize = 18.dp
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AcademyLogoAvatar(logoPath = logoPath, contentDescription = academyName, sizeDp = 54)
                        LiquidGlassOutlinedButton(
                            text = "Logo",
                            icon = Icons.Rounded.PhotoCamera,
                            minHeight = 44.dp,
                            onClick = { logoPicker.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassOutlinedButton(
                            text = "Campus",
                            icon = Icons.Rounded.PhotoCamera,
                            minHeight = 44.dp,
                            onClick = { profilePicker.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = academyName,
                        onValueChange = { academyName = it },
                        label = { Text("Institution Name*") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Phone Contact") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Campus Address") }, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pdfNote, onValueChange = { pdfNote = it }, label = { Text("PDF Motto / Header Note") }, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())

                    Text("Theme Palette Presets", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(colorPresets) { (label, pair) ->
                            LiquidGlassChip(
                                selected = primaryHex.equals(pair.first, true) && secondaryHex.equals(pair.second, true),
                                onClick = { primaryHex = pair.first; secondaryHex = pair.second },
                                label = label
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = primaryHex, onValueChange = { primaryHex = it }, label = { Text("Primary Hex") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = secondaryHex, onValueChange = { secondaryHex = it }, label = { Text("Secondary Hex") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = currency, onValueChange = { currency = it }, label = { Text("Currency") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = defaultFee, onValueChange = { defaultFee = it }, label = { Text("Default Fee") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                    }

                    Text("Grading & Passing Rules (%)", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = passingPct, onValueChange = { passingPct = it }, label = { Text("Pass %") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeAPlus, onValueChange = { gradeAPlus = it }, label = { Text("A+ >=") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeA, onValueChange = { gradeA = it }, label = { Text("A >=") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = gradeB, onValueChange = { gradeB = it }, label = { Text("B >=") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeC, onValueChange = { gradeC = it }, label = { Text("C >=") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gradeD, onValueChange = { gradeD = it }, label = { Text("D >=") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.weight(1f))
                    }

                    LiquidGlassButton(
                        text = "Save Institution & Grading Settings",
                        onClick = {
                            viewModel.saveAcademyProfile(
                                active.copy(
                                    name = academyName.trim(),
                                    logoPath = logoPath,
                                    profileImagePath = profileImagePath,
                                    address = address.trim(),
                                    contactNumber = contact.trim(),
                                    whatsappNumber = whatsapp.trim(),
                                    pdfHeaderNote = pdfNote.trim(),
                                    primaryColorHex = primaryHex.trim(),
                                    secondaryColorHex = secondaryHex.trim(),
                                    currency = currency.trim().ifBlank { "PKR" },
                                    defaultMonthlyFee = defaultFee.toDoubleOrNull() ?: 3500.0,
                                    passingPercentage = passingPct.toDoubleOrNull() ?: 33.0,
                                    gradeAPlusThreshold = gradeAPlus.toDoubleOrNull() ?: 90.0,
                                    gradeAThreshold = gradeA.toDoubleOrNull() ?: 80.0,
                                    gradeBThreshold = gradeB.toDoubleOrNull() ?: 70.0,
                                    gradeCThreshold = gradeC.toDoubleOrNull() ?: 60.0,
                                    gradeDThreshold = gradeD.toDoubleOrNull() ?: 50.0
                                ),
                                switchToNew = false
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 2. Teachers & Staff Directory
        item {
            SectionCard("Teachers & Staff Directory") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val staffList = state.users.filter { it.id != 1L }
                        Text(
                            text = "${staffList.size} Staff Account${if (staffList.size == 1) "" else "s"} + Primary Admin",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassAddIconButton(
                            onClick = { showAddStaff = true },
                            contentDescription = "Add Teacher or Staff"
                        )
                    }

                    val staffMembers = state.users.filter { it.id != 1L }
                    if (staffMembers.isEmpty()) {
                        EmptyHint("No teachers or staff members added yet. Tap + to add faculty or office staff records.")
                    } else {
                        staffMembers.forEach { member ->
                            LiquidGlassCard(
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.displayName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "@${member.username} • ${member.role.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LiquidGlassIconButton(
                                        icon = Icons.Rounded.Delete,
                                        contentDescription = strings.delete,
                                        onClick = { viewModel.deleteStaffMember(member) },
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

        // 3. App Lock / Fingerprint
        item {
            SectionCard("App Lock / Fingerprint") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = if (biometricCapability == BiometricCapability.AVAILABLE) emsColors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text("Fingerprint Biometric Unlock", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    biometricStatusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = state.settings.biometricLockEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && biometricCapability != BiometricCapability.AVAILABLE) {
                                    viewModel.reportBiometricError(biometricStatusText)
                                } else {
                                    viewModel.setBiometricLockEnabled(enabled)
                                }
                            }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidGlassOutlinedButton(
                            text = "Change PIN",
                            minHeight = 46.dp,
                            onClick = { showChangePin = true },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassOutlinedButton(
                            text = "Lock App",
                            icon = Icons.Rounded.Lock,
                            minHeight = 46.dp,
                            onClick = { viewModel.logout() },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                    val hasQ = state.settings.recoveryQuestion.isNotBlank() && state.settings.recoveryAnswerHash.isNotBlank()
                    val hasKey = state.settings.recoveryKeyHash.isNotBlank()
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Offline Password Recovery",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Security Question: ${if (hasQ) "Configured" else "Not set"} • Backup Recovery Key: ${if (hasKey) "Active" else "Not generated"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.recoverySettingsFeedback?.let { (msg, isErr) ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isErr) MaterialTheme.colorScheme.error else emsColors.success
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            LiquidGlassOutlinedButton(
                                text = "Security Q&A",
                                icon = Icons.Rounded.HelpOutline,
                                minHeight = 46.dp,
                                onClick = { showRecoveryQuestionDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                            LiquidGlassOutlinedButton(
                                text = "Recovery Key",
                                icon = Icons.Rounded.Key,
                                minHeight = 46.dp,
                                onClick = { showRegenerateKeyDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 4. Appearance & Language
        item {
            SectionCard("Appearance & Language") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = timeoutMins,
                        onValueChange = { timeoutMins = it },
                        label = { Text("Auto-Lock Timeout (Minutes)") },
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
                        Text(strings.language, fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidGlassChip(selected = language == "en", onClick = { language = "en" }, label = "English")
                            LiquidGlassChip(selected = language == "ur", onClick = { language = "ur" }, label = "اردو (RTL)")
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.darkMode, fontWeight = FontWeight.Medium)
                        Switch(checked = darkMode, onCheckedChange = { darkMode = it })
                    }

                    LiquidGlassButton(
                        text = "Save Appearance & Language",
                        onClick = { viewModel.updatePreferences(language, darkMode, timeoutMins) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 5. Backup & Data Safety
        item {
            SectionCard(strings.backupRestore) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Last Backup: ${state.settings.lastBackupDate.ifBlank { "Never backed up" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LiquidGlassButton(
                        text = strings.exportBackup,
                        onClick = { viewModel.exportAndShareBackup() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LiquidGlassOutlinedButton(
                        text = "Quick Share ZIP Backup",
                        icon = Icons.Rounded.Archive,
                        minHeight = 46.dp,
                        onClick = { viewModel.exportAndShareBackupZip() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    LiquidGlassOutlinedButton(
                        text = "${strings.importBackup} (JSON / ZIP)",
                        minHeight = 46.dp,
                        onClick = { restorePicker.launch(arrayOf("application/zip", "application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 6. About EMS
        item {
            SectionCard(strings.aboutEms) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AcademyLogoAvatar(logoPath = null, contentDescription = "EMS", sizeDp = 48)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("EMS — Education Management System", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "Application Version: 7.0",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        "Created & Developed by Muhammad Aliyaan Umar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LiquidGlassOutlinedButton(
                        text = "View About EMS & Credits",
                        icon = Icons.Rounded.Info,
                        minHeight = 46.dp,
                        onClick = onOpenAbout,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showNewAcademy) {
        var newName by remember { mutableStateOf("") }
        var newAddress by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        LiquidGlassDialog(
            onDismissRequest = { showNewAcademy = false },
            title = "Create Institution Profile",
            confirmText = "Create & Switch",
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.saveAcademyProfile(
                    AcademyProfileEntity(
                        name = newName.trim(),
                        address = newAddress.trim().ifBlank { "Campus Branch" },
                        contactNumber = newPhone.trim(),
                        whatsappNumber = newPhone.trim()
                    ),
                    switchToNew = true,
                    onSuccess = { showNewAcademy = false }
                )
            }
        ) {
            OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Institution Name*") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newAddress, onValueChange = { newAddress = it }, label = { Text("Campus Address") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("Contact / WhatsApp") }, singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        }
    }

    if (showAddStaff) {
        var displayName by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(UserRole.TEACHER) }
        var passcode by remember { mutableStateOf("") }
        LiquidGlassDialog(
            onDismissRequest = { showAddStaff = false },
            title = "Add Teacher / Staff Member",
            confirmText = strings.save,
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.saveStaffMember(displayName, username, role, passcode) {
                    showAddStaff = false
                }
            }
        ) {
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Full Name*") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username / Code*") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Role", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(UserRole.TEACHER, UserRole.STAFF).forEach { r ->
                    LiquidGlassChip(
                        selected = role == r,
                        onClick = { role = r },
                        label = r.name
                    )
                }
            }
            OutlinedTextField(
                value = passcode,
                onValueChange = { passcode = it },
                label = { Text("Passcode (optional, default 1234)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    deletingAcademy?.let { target ->
        LiquidGlassDialog(
            onDismissRequest = { deletingAcademy = null },
            title = "Delete Institution Profile",
            confirmText = strings.delete,
            dismissText = strings.cancel,
            isDestructive = true,
            onConfirm = {
                viewModel.deleteAcademyProfile(target)
                deletingAcademy = null
            }
        ) {
            Text("Remove institution profile \"${target.name}\"?")
        }
    }

    if (showChangePin) {
        var current by remember { mutableStateOf("") }
        var next by remember { mutableStateOf("") }
        var confirm by remember { mutableStateOf("") }
        LiquidGlassDialog(
            onDismissRequest = { showChangePin = false },
            title = strings.changePin,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.changeAdminPin(current, next, confirm) {
                    showChangePin = false
                }
            }
        ) {
            OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("Current PIN") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = next, onValueChange = { next = it }, label = { Text("New PIN (min 4 chars)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = confirm, onValueChange = { confirm = it }, label = { Text("Confirm New PIN") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = fieldShape, colors = fieldColors, modifier = Modifier.fillMaxWidth())
        }
    }

    if (showRecoveryQuestionDialog) {
        var current by remember { mutableStateOf("") }
        var question by remember {
            mutableStateOf(
                state.settings.recoveryQuestion.ifBlank {
                    "What is the name of the city where your institution was founded?"
                }
            )
        }
        var answer by remember { mutableStateOf("") }
        LiquidGlassDialog(
            onDismissRequest = { showRecoveryQuestionDialog = false },
            title = "Update Security Question",
            confirmText = strings.save,
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.updateRecoveryQuestion(current, question, answer) {
                    showRecoveryQuestionDialog = false
                }
            }
        ) {
            OutlinedTextField(
                value = current,
                onValueChange = { current = it },
                label = { Text("Current PIN") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                label = { Text("Security Question") },
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                label = { Text("New Recovery Answer") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showRegenerateKeyDialog) {
        var current by remember { mutableStateOf("") }
        LiquidGlassDialog(
            onDismissRequest = { showRegenerateKeyDialog = false },
            title = "Generate Backup Recovery Key",
            confirmText = "Generate Key",
            dismissText = strings.cancel,
            onConfirm = {
                viewModel.regenerateRecoveryKey(current) {
                    showRegenerateKeyDialog = false
                }
            }
        ) {
            Text(
                "Enter your current PIN to generate a new one-time backup recovery key. Any previous key will be replaced.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = current,
                onValueChange = { current = it },
                label = { Text("Current PIN") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    state.generatedRecoveryKeyOnce?.let { recoveryCode ->
        var copied by remember { mutableStateOf(false) }
        LiquidGlassDialog(
            onDismissRequest = { viewModel.dismissGeneratedRecoveryKey() },
            title = "Save Your Recovery Key",
            confirmText = "Done",
            dismissText = "Close",
            onConfirm = { viewModel.dismissGeneratedRecoveryKey() }
        ) {
            Text(
                "Store this key safely offline. For security, it is only hashed and displayed once.",
                style = MaterialTheme.typography.bodySmall
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = recoveryCode,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }
            LiquidGlassOutlinedButton(
                text = if (copied) "Copied" else "Copy Key",
                icon = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                minHeight = 44.dp,
                onClick = {
                    clipboard.setText(AnnotatedString(recoveryCode))
                    copied = true
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    state.pendingRestoreSummary?.let { summary ->
        LiquidGlassDialog(
            onDismissRequest = { viewModel.cancelRestore() },
            title = "Confirm Database Restore",
            confirmText = "Restore Data",
            dismissText = strings.cancel,
            onConfirm = { viewModel.confirmRestore() }
        ) {
            Text("Backup Date: ${summary.exportedAt}")
            Text("Institutions: ${summary.academyCount}  •  Students: ${summary.studentCount}")
            Text("Attendance: ${summary.attendanceCount}  •  Fee Records: ${summary.feeCount}")
            Text("Exams: ${summary.examCount}  •  Study Plans: ${summary.studyPlanCount}")
            Text(
                "Restoring will replace current local records. Continue?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
