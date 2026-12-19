package com.ignitescience.academy.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ignitescience.academy.IgniteAcademyApp
import com.ignitescience.academy.data.backup.BackupSummary
import com.ignitescience.academy.data.entity.AcademyProfileEntity
import com.ignitescience.academy.data.entity.AttendanceEntity
import com.ignitescience.academy.data.entity.AttendanceStatus
import com.ignitescience.academy.data.entity.ClassSubjectTemplateEntity
import com.ignitescience.academy.data.entity.ExamEntity
import com.ignitescience.academy.data.entity.ExamMarkEntity
import com.ignitescience.academy.data.entity.ExamRemarkEntity
import com.ignitescience.academy.data.entity.ExamSubjectEntity
import com.ignitescience.academy.data.entity.ExamType
import com.ignitescience.academy.data.entity.FeePaymentEntity
import com.ignitescience.academy.data.entity.NoticeCategory
import com.ignitescience.academy.data.entity.NoticeEntity
import com.ignitescience.academy.data.entity.StaffAttendanceEntity
import com.ignitescience.academy.data.entity.StaffEntity
import com.ignitescience.academy.data.entity.StudentEntity
import com.ignitescience.academy.data.entity.StudyPlanEntity
import com.ignitescience.academy.data.entity.StudyPlanPeriod
import com.ignitescience.academy.data.entity.TaskPriority
import com.ignitescience.academy.data.entity.TimetableEntryEntity
import com.ignitescience.academy.data.entity.UserAccountEntity
import com.ignitescience.academy.data.entity.UserRole
import com.ignitescience.academy.data.pdf.PdfReportGenerator
import com.ignitescience.academy.data.prefs.AcademySettings
import com.ignitescience.academy.data.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AuthStage {
    SPLASH, FIRST_RUN_SETUP, LOCKED, UNLOCKED
}

data class TopPerformer(
    val student: StudentEntity,
    val averagePct: Double
)

data class SubjectAverage(
    val subjectName: String,
    val averagePct: Double
)

data class StudentPerformanceReport(
    val attendancePct: Double,
    val averageExamPct: Double,
    val subjectAverages: List<SubjectAverage>,
    val strengths: List<String>,
    val improvementAreas: List<String>,
    val monthlySummaries: List<Pair<String, Double>>
)

data class AcademyUiState(
    val authStage: AuthStage = AuthStage.SPLASH,
    val settings: AcademySettings = AcademySettings(),
    val academyProfiles: List<AcademyProfileEntity> = listOf(AcademyProfileEntity(id = 1L)),
    val activeAcademy: AcademyProfileEntity = AcademyProfileEntity(id = 1L),
    val allStudentCodes: Set<String> = emptySet(),
    val maxStudentId: Long = 0L,
    val students: List<StudentEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val fees: List<FeePaymentEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val subjects: List<ExamSubjectEntity> = emptyList(),
    val marks: List<ExamMarkEntity> = emptyList(),
    val remarks: List<ExamRemarkEntity> = emptyList(),
    val classSubjects: List<ClassSubjectTemplateEntity> = emptyList(),
    val studyPlans: List<StudyPlanEntity> = emptyList(),
    val timetable: List<TimetableEntryEntity> = emptyList(),
    val notices: List<NoticeEntity> = emptyList(),
    val users: List<UserAccountEntity> = emptyList(),
    val staffMembers: List<StaffEntity> = emptyList(),
    val staffAttendance: List<StaffAttendanceEntity> = emptyList(),
    val feedbackMessage: String? = null,
    val isError: Boolean = false,
    val pendingRestoreJson: String? = null,
    val pendingRestoreSummary: BackupSummary? = null,
    val pendingInitialRecoveryKey: String? = null,
    val recoveryVerifiedMethod: String? = null,
    val recoveryDialogError: String? = null,
    val generatedRecoveryKeyOnce: String? = null,
    val recoverySettingsFeedback: Pair<String, Boolean>? = null,
    val isExportingPdf: Boolean = false
) {
    val todayDate: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val currentMonth: String
        get() = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    val activeStudents: List<StudentEntity>
        get() = students.filter { it.isActive }

    val todayAttendance: List<AttendanceEntity>
        get() = attendance.filter { it.date == todayDate }

    val presentTodayCount: Int
        get() = todayAttendance.count { it.status == AttendanceStatus.PRESENT }

    val absentTodayCount: Int
        get() = todayAttendance.count { it.status == AttendanceStatus.ABSENT }

    val monthlyCollectionAmount: Double
        get() = fees.filter { it.feeMonth == currentMonth }.sumOf { it.amountPaid }

    val pendingFeesTotal: Double
        get() = activeStudents.sumOf { s ->
            val paid = fees.firstOrNull { it.studentId == s.id && it.feeMonth == currentMonth }?.amountPaid ?: 0.0
            (s.monthlyFee - paid).coerceAtLeast(0.0)
        }

    val pendingStudyTasksCount: Int
        get() = studyPlans.count { !it.isCompleted }

    val completedStudyTasksCount: Int
        get() = studyPlans.count { it.isCompleted }

    val activeStaffCount: Int
        get() = staffMembers.count { it.status.equals("Active", ignoreCase = true) }

    val totalMonthlyPayroll: Double
        get() = staffMembers
            .filter { it.status.equals("Active", ignoreCase = true) }
            .sumOf { it.monthlySalary }

    val todayStaffAttendance: List<StaffAttendanceEntity>
        get() = staffAttendance.filter { it.date == todayDate }

    val topPerformers: List<TopPerformer>
        get() {
            if (exams.isEmpty() || marks.isEmpty()) return emptyList()
            return activeStudents.mapNotNull { student ->
                val studentMarks = marks.filter { it.studentId == student.id }
                if (studentMarks.isEmpty()) return@mapNotNull null
                val examIds = studentMarks.map { it.examId }.distinct()
                val pcts = examIds.mapNotNull { eid ->
                    val subs = subjects.filter { it.examId == eid }
                    val maxTot = subs.sumOf { it.totalMarks }
                    if (maxTot <= 0) return@mapNotNull null
                    val obtTot = subs.sumOf { sub ->
                        studentMarks.firstOrNull { it.examId == eid && it.subjectId == sub.id }?.obtainedMarks ?: 0.0
                    }
                    (obtTot / maxTot) * 100.0
                }
                if (pcts.isEmpty()) null else TopPerformer(student, pcts.average())
            }.sortedByDescending { it.averagePct }.take(5)
        }

    fun computeStudentPerformance(studentId: Long): StudentPerformanceReport {
        val att = attendance.filter { it.studentId == studentId }
        val present = att.count { it.status == AttendanceStatus.PRESENT }
        val attPct = if (att.isEmpty()) 0.0 else (present * 100.0 / att.size)

        val studentMarks = marks.filter { it.studentId == studentId }
        val perSubject = mutableMapOf<String, MutableList<Double>>()
        val monthly = mutableMapOf<String, MutableList<Double>>()
        val examPcts = mutableListOf<Double>()

        exams.forEach { ex ->
            val subs = subjects.filter { it.examId == ex.id }
            val exMarks = studentMarks.filter { it.examId == ex.id }
            if (subs.isNotEmpty() && exMarks.isNotEmpty()) {
                val totMax = subs.sumOf { it.totalMarks }
                var totObt = 0.0
                subs.forEach { sub ->
                    val m = exMarks.firstOrNull { it.subjectId == sub.id }
                    if (m != null && sub.totalMarks > 0) {
                        totObt += m.obtainedMarks
                        val subPct = (m.obtainedMarks / sub.totalMarks) * 100.0
                        perSubject.getOrPut(sub.subjectName) { mutableListOf() }.add(subPct)
                    }
                }
                if (totMax > 0) {
                    val pct = (totObt / totMax) * 100.0
                    examPcts.add(pct)
                    val ym = ex.examDate.take(7)
                    if (ym.length == 7) {
                        monthly.getOrPut(ym) { mutableListOf() }.add(pct)
                    }
                }
            }
        }

        val subAvgs = perSubject.map { (name, list) -> SubjectAverage(name, list.average()) }
            .sortedByDescending { it.averagePct }
        val strengths = subAvgs.filter { it.averagePct >= 75.0 }.map { "${it.subjectName} (${"%.0f".format(it.averagePct)}%)" }
        val weaknesses = subAvgs.filter { it.averagePct < 50.0 }.map { "${it.subjectName} (${"%.0f".format(it.averagePct)}%)" }
        val monthList = monthly.entries.sortedBy { it.key }.map { it.key to it.value.average() }

        return StudentPerformanceReport(
            attendancePct = attPct,
            averageExamPct = if (examPcts.isEmpty()) 0.0 else examPcts.average(),
            subjectAverages = subAvgs,
            strengths = strengths,
            improvementAreas = weaknesses,
            monthlySummaries = monthList
        )
    }
}

class AcademyViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as IgniteAcademyApp
    private val repo = app.repository
    private val prefs = app.preferences
    private val backupManager = app.backupManager
    private val pdfGenerator = app.pdfGenerator

    private data class RecoveryUiState(
        val pendingInitialRecoveryKey: String? = null,
        val verifiedMethod: String? = null,
        val verifiedAtMs: Long = 0L,
        val dialogError: String? = null,
        val generatedRecoveryKeyOnce: String? = null,
        val settingsFeedback: Pair<String, Boolean>? = null
    )

    private val authStage = MutableStateFlow(AuthStage.SPLASH)
    private val feedback = MutableStateFlow<Pair<String, Boolean>?>(null)
    private val pendingRestore = MutableStateFlow<Pair<String, BackupSummary>?>(null)
    private val recoveryUiState = MutableStateFlow(RecoveryUiState())
    private val exportingPdf = MutableStateFlow(false)
    private var lastActivityMs = System.currentTimeMillis()
    private var failedRecoveryAttempts = 0
    private var recoveryLockoutUntilMs = 0L

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<AcademyUiState> = combine(
        authStage,
        prefs.settingsFlow,
        repo.academyProfiles,
        repo.students,
        repo.attendance,
        repo.fees,
        repo.exams,
        repo.examSubjects,
        repo.examMarks,
        repo.examRemarks,
        repo.classSubjects,
        repo.studyPlans,
        repo.timetable,
        repo.notices,
        repo.users,
        feedback,
        pendingRestore
    ) { values ->
        val currentAuth = values[0] as AuthStage
        val settings = values[1] as AcademySettings
        val profiles = (values[2] as List<AcademyProfileEntity>).ifEmpty { listOf(AcademyProfileEntity(id = 1L)) }
        val activeAcademy = profiles.firstOrNull { it.id == settings.activeAcademyId } ?: profiles.first()
        val academyId = activeAcademy.id

        val allStudents = values[3] as List<StudentEntity>
        val scopedStudents = allStudents.filter { it.academyId == academyId }
        val scopedStudentIds = scopedStudents.map { it.id }.toSet()

        val allAttendance = values[4] as List<AttendanceEntity>
        val scopedAttendance = allAttendance.filter { it.studentId in scopedStudentIds }

        val allFees = values[5] as List<FeePaymentEntity>
        val scopedFees = allFees.filter { it.studentId in scopedStudentIds }

        val allExams = values[6] as List<ExamEntity>
        val scopedExams = allExams.filter { it.academyId == academyId }
        val scopedExamIds = scopedExams.map { it.id }.toSet()

        val allSubjects = values[7] as List<ExamSubjectEntity>
        val scopedSubjects = allSubjects.filter { it.examId in scopedExamIds }

        val allMarks = values[8] as List<ExamMarkEntity>
        val scopedMarks = allMarks.filter { it.examId in scopedExamIds }

        val allRemarks = values[9] as List<ExamRemarkEntity>
        val scopedRemarks = allRemarks.filter { it.examId in scopedExamIds }

        val allClassSubjects = values[10] as List<ClassSubjectTemplateEntity>
        val scopedClassSubjects = allClassSubjects.filter { it.academyId == academyId }

        val allStudyPlans = values[11] as List<StudyPlanEntity>
        val scopedStudyPlans = allStudyPlans.filter { it.academyId == academyId }

        val allTimetable = values[12] as List<TimetableEntryEntity>
        val scopedTimetable = allTimetable.filter { it.academyId == academyId }

        val allNotices = values[13] as List<NoticeEntity>
        val scopedNotices = allNotices.filter { it.academyId == academyId }

        val users = values[14] as List<UserAccountEntity>
        val fb = values[15] as? Pair<String, Boolean>
        val pr = values[16] as? Pair<String, BackupSummary>

        AcademyUiState(
            authStage = currentAuth,
            settings = settings,
            academyProfiles = profiles,
            activeAcademy = activeAcademy,
            allStudentCodes = allStudents.map { it.studentCode }.toSet(),
            maxStudentId = allStudents.maxOfOrNull { it.id } ?: 0L,
            students = scopedStudents,
            attendance = scopedAttendance,
            fees = scopedFees,
            exams = scopedExams,
            subjects = scopedSubjects,
            marks = scopedMarks,
            remarks = scopedRemarks,
            classSubjects = scopedClassSubjects,
            studyPlans = scopedStudyPlans,
            timetable = scopedTimetable,
            notices = scopedNotices,
            users = users,
            feedbackMessage = fb?.first,
            isError = fb?.second ?: false,
            pendingRestoreJson = pr?.first,
            pendingRestoreSummary = pr?.second
        )
    }.combine(recoveryUiState) { base, rec ->
        base.copy(
            pendingInitialRecoveryKey = rec.pendingInitialRecoveryKey,
            recoveryVerifiedMethod = rec.verifiedMethod,
            recoveryDialogError = rec.dialogError,
            generatedRecoveryKeyOnce = rec.generatedRecoveryKeyOnce,
            recoverySettingsFeedback = rec.settingsFeedback
        )
    }.combine(exportingPdf) { base, busy ->
        base.copy(isExportingPdf = busy)
    }.combine(repo.staffMembers) { base, allStaff ->
        base.copy(staffMembers = allStaff.filter { it.academyId == base.activeAcademy.id })
    }.combine(repo.staffAttendance) { base, allStaffAtt ->
        val scopedStaffIds = base.staffMembers.map { it.id }.toSet()
        base.copy(staffAttendance = allStaffAtt.filter { it.staffId in scopedStaffIds })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AcademyUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureDefaultAcademyAndCurriculum()
            delay(1300)
            val currentSettings = prefs.settingsFlow.first()
            authStage.value = if (currentSettings.adminPinHash.isBlank()) {
                AuthStage.FIRST_RUN_SETUP
            } else {
                AuthStage.LOCKED
            }
        }
        startSessionTimeoutMonitor()
    }

    private fun startSessionTimeoutMonitor() {
        viewModelScope.launch {
            while (true) {
                delay(15_000)
                if (authStage.value == AuthStage.UNLOCKED) {
                    val timeoutMs = uiState.value.settings.sessionTimeoutMinutes.coerceAtLeast(1) * 60_000L
                    if (System.currentTimeMillis() - lastActivityMs > timeoutMs) {
                        authStage.value = AuthStage.LOCKED
                        showMessage("Session locked due to inactivity", isError = false)
                    }
                }
            }
        }
    }

    fun touchActivity() {
        lastActivityMs = System.currentTimeMillis()
    }

    fun clearFeedback() {
        feedback.value = null
    }

    private fun showMessage(msg: String, isError: Boolean = false) {
        feedback.value = msg to isError
    }

    fun setupAdminPin(
        pin: String,
        confirmPin: String,
        recoveryQuestion: String = "",
        recoveryAnswer: String = ""
    ) {
        if (pin.isBlank() || pin.length < 4) {
            showMessage("PIN/Password must be at least 4 non-blank characters", true)
            return
        }
        if (pin != confirmPin) {
            showMessage("PIN confirmation does not match", true)
            return
        }
        if (recoveryQuestion.trim().length < 5) {
            showMessage("Please select or enter a security question (min 5 characters)", true)
            return
        }
        val normalizedAnswer = PasswordHasher.normalizeRecoveryAnswer(recoveryAnswer)
        if (normalizedAnswer.length < 2) {
            showMessage("Recovery answer must be at least 2 characters", true)
            return
        }
        viewModelScope.launch {
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashSecret(pin, salt)
            prefs.saveAdminCredentials(hash, salt)

            val ansSalt = PasswordHasher.generateSalt()
            val ansHash = PasswordHasher.hashSecret(normalizedAnswer, ansSalt)
            prefs.saveRecoveryQuestion(recoveryQuestion.trim(), ansHash, ansSalt)

            val recoveryCode = PasswordHasher.generateRecoveryCode()
            val keySalt = PasswordHasher.generateSalt()
            val keyHash = PasswordHasher.hashSecret(PasswordHasher.normalizeRecoveryCode(recoveryCode), keySalt)
            prefs.saveRecoveryKey(keyHash, keySalt)

            syncAdminUserAccount(hash, salt)
            recoveryUiState.value = RecoveryUiState(pendingInitialRecoveryKey = recoveryCode)
        }
    }

    fun acknowledgeInitialRecoveryKey() {
        recoveryUiState.value = recoveryUiState.value.copy(pendingInitialRecoveryKey = null)
        lastActivityMs = System.currentTimeMillis()
        authStage.value = AuthStage.UNLOCKED
        showMessage("Administrator security configured")
    }

    private suspend fun syncAdminUserAccount(hash: String, salt: String) {
        val existingAdmin = uiState.value.users.firstOrNull { it.id == 1L }
        repo.ensureUserAccount(
            UserAccountEntity(
                id = 1L,
                username = existingAdmin?.username ?: "admin",
                displayName = existingAdmin?.displayName ?: "Administrator",
                role = existingAdmin?.role ?: UserRole.ADMIN,
                passwordHash = hash,
                passwordSalt = salt,
                isActive = existingAdmin?.isActive ?: true,
                createdAt = existingAdmin?.createdAt ?: System.currentTimeMillis()
            )
        )
    }

    fun login(pin: String) {
        val settings = uiState.value.settings
        if (PasswordHasher.verifySecret(pin, settings.adminPinSalt, settings.adminPinHash)) {
            failedRecoveryAttempts = 0
            recoveryLockoutUntilMs = 0L
            recoveryUiState.value = RecoveryUiState()
            lastActivityMs = System.currentTimeMillis()
            authStage.value = AuthStage.UNLOCKED
            clearFeedback()
        } else {
            showMessage("Invalid PIN or password", true)
        }
    }

    fun verifyRecoverySecret(method: String, secret: String) {
        val now = System.currentTimeMillis()
        if (recoveryLockoutUntilMs > now) {
            val remaining = ((recoveryLockoutUntilMs - now + 999L) / 1000L).toInt()
            recoveryUiState.value = recoveryUiState.value.copy(
                dialogError = "Too many failed recovery attempts. Wait ${remaining}s and try again."
            )
            return
        }
        if (secret.isBlank()) {
            recoveryUiState.value = recoveryUiState.value.copy(
                dialogError = if (method == "question") "Please enter your recovery answer." else "Please enter your backup recovery key."
            )
            return
        }
        val settings = uiState.value.settings
        val valid = when (method) {
            "question" -> {
                settings.recoveryQuestion.isNotBlank() &&
                    PasswordHasher.verifySecret(
                        PasswordHasher.normalizeRecoveryAnswer(secret),
                        settings.recoveryAnswerSalt,
                        settings.recoveryAnswerHash
                    )
            }
            "key" -> {
                PasswordHasher.verifySecret(
                    PasswordHasher.normalizeRecoveryCode(secret),
                    settings.recoveryKeySalt,
                    settings.recoveryKeyHash
                )
            }
            else -> false
        }

        if (!valid) {
            failedRecoveryAttempts += 1
            val errorMsg = if (failedRecoveryAttempts >= 5) {
                recoveryLockoutUntilMs = now + 30_000L
                failedRecoveryAttempts = 0
                "Verification failed. Recovery locked for 30 seconds."
            } else {
                val left = 5 - failedRecoveryAttempts
                "Verification failed. $left attempt${if (left == 1) "" else "s"} remaining before cooldown."
            }
            recoveryUiState.value = recoveryUiState.value.copy(dialogError = errorMsg)
            return
        }

        failedRecoveryAttempts = 0
        recoveryLockoutUntilMs = 0L
        recoveryUiState.value = recoveryUiState.value.copy(
            verifiedMethod = method,
            verifiedAtMs = now,
            dialogError = null
        )
    }

    fun markBiometricRecoveryVerified() {
        if (!uiState.value.settings.biometricLockEnabled) {
            recoveryUiState.value = recoveryUiState.value.copy(
                dialogError = "Biometric unlock is not enabled for this account."
            )
            return
        }
        recoveryUiState.value = recoveryUiState.value.copy(
            verifiedMethod = "biometric",
            verifiedAtMs = System.currentTimeMillis(),
            dialogError = null
        )
    }

    fun resetPasswordViaRecovery(
        newPin: String,
        confirmPin: String,
        onSuccess: () -> Unit = {}
    ) {
        val currentRecovery = recoveryUiState.value
        val now = System.currentTimeMillis()
        if (currentRecovery.verifiedMethod.isNullOrBlank() || now - currentRecovery.verifiedAtMs > 10 * 60_000L) {
            recoveryUiState.value = RecoveryUiState(
                dialogError = "Identity verification expired. Please verify your identity again."
            )
            return
        }
        if (newPin.isBlank() || newPin.length < 4) {
            recoveryUiState.value = currentRecovery.copy(
                dialogError = "New PIN / Password must be at least 4 non-blank characters."
            )
            return
        }
        if (newPin != confirmPin) {
            recoveryUiState.value = currentRecovery.copy(
                dialogError = "Password confirmation does not match."
            )
            return
        }

        val usedKeyMethod = currentRecovery.verifiedMethod == "key"
        viewModelScope.launch {
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashSecret(newPin, salt)
            prefs.saveAdminCredentials(hash, salt)
            syncAdminUserAccount(hash, salt)
            if (usedKeyMethod) {
                prefs.clearRecoveryKey()
            }
            recoveryUiState.value = RecoveryUiState()
            authStage.value = AuthStage.LOCKED
            onSuccess()
            showMessage(
                if (usedKeyMethod) {
                    "Password reset! One-time recovery key deactivated. Sign in with your new password."
                } else {
                    "Password reset successfully. Sign in with your new PIN / password."
                }
            )
        }
    }

    fun clearRecoveryFlow() {
        recoveryUiState.value = recoveryUiState.value.copy(
            verifiedMethod = null,
            verifiedAtMs = 0L,
            dialogError = null
        )
    }

    fun updateRecoveryQuestion(
        currentPin: String,
        question: String,
        answer: String,
        onSuccess: () -> Unit = {}
    ) {
        val settings = uiState.value.settings
        if (!PasswordHasher.verifySecret(currentPin, settings.adminPinSalt, settings.adminPinHash)) {
            recoveryUiState.value = recoveryUiState.value.copy(
                settingsFeedback = "Current PIN is incorrect" to true
            )
            showMessage("Current PIN is incorrect", true)
            return
        }
        if (question.trim().length < 5) {
            recoveryUiState.value = recoveryUiState.value.copy(
                settingsFeedback = "Security question must be at least 5 characters" to true
            )
            showMessage("Security question must be at least 5 characters", true)
            return
        }
        val normalized = PasswordHasher.normalizeRecoveryAnswer(answer)
        if (normalized.length < 2) {
            recoveryUiState.value = recoveryUiState.value.copy(
                settingsFeedback = "Recovery answer must be at least 2 characters" to true
            )
            showMessage("Recovery answer must be at least 2 characters", true)
            return
        }
        viewModelScope.launch {
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashSecret(normalized, salt)
            prefs.saveRecoveryQuestion(question.trim(), hash, salt)
            recoveryUiState.value = recoveryUiState.value.copy(
                settingsFeedback = "Security question and answer updated" to false
            )
            onSuccess()
            showMessage("Security question updated")
        }
    }

    fun regenerateRecoveryKey(currentPin: String, onSuccess: () -> Unit = {}) {
        val settings = uiState.value.settings
        if (!PasswordHasher.verifySecret(currentPin, settings.adminPinSalt, settings.adminPinHash)) {
            recoveryUiState.value = recoveryUiState.value.copy(
                settingsFeedback = "Current PIN is incorrect" to true
            )
            showMessage("Current PIN is incorrect", true)
            return
        }
        viewModelScope.launch {
            val code = PasswordHasher.generateRecoveryCode()
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashSecret(PasswordHasher.normalizeRecoveryCode(code), salt)
            prefs.saveRecoveryKey(hash, salt)
            recoveryUiState.value = recoveryUiState.value.copy(
                generatedRecoveryKeyOnce = code,
                settingsFeedback = "New backup recovery key generated" to false
            )
            onSuccess()
        }
    }

    fun dismissGeneratedRecoveryKey() {
        recoveryUiState.value = recoveryUiState.value.copy(generatedRecoveryKeyOnce = null)
    }

    fun changeAdminPin(
        currentPin: String,
        newPin: String,
        confirmPin: String,
        onSuccess: () -> Unit = {}
    ) {
        val settings = uiState.value.settings
        if (!PasswordHasher.verifySecret(currentPin, settings.adminPinSalt, settings.adminPinHash)) {
            showMessage("Current PIN is incorrect", true)
            return
        }
        if (newPin.isBlank() || newPin.length < 4 || newPin != confirmPin) {
            showMessage("New PIN must be at least 4 characters and match confirmation", true)
            return
        }
        viewModelScope.launch {
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashSecret(newPin, salt)
            prefs.saveAdminCredentials(hash, salt)
            syncAdminUserAccount(hash, salt)
            onSuccess()
            showMessage("PIN updated successfully")
        }
    }

    fun logout() {
        authStage.value = AuthStage.LOCKED
    }

    fun unlockWithBiometric() {
        lastActivityMs = System.currentTimeMillis()
        authStage.value = AuthStage.UNLOCKED
        clearFeedback()
    }

    fun reportBiometricError(message: String) {
        showMessage(message, true)
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        touchActivity()
        viewModelScope.launch {
            prefs.setBiometricLockEnabled(enabled)
            showMessage(
                if (enabled) "Fingerprint unlock enabled"
                else "Fingerprint unlock disabled"
            )
        }
    }

    fun switchAcademy(academyId: Long) {
        touchActivity()
        viewModelScope.launch {
            prefs.setActiveAcademyId(academyId)
            val target = uiState.value.academyProfiles.firstOrNull { it.id == academyId }
            if (target != null) {
                prefs.updateSettings(
                    academyName = target.name,
                    academyContact = target.contactNumber,
                    academyAddress = target.address,
                    language = uiState.value.settings.language,
                    isDarkMode = uiState.value.settings.isDarkMode,
                    currency = target.currency,
                    defaultMonthlyFee = target.defaultMonthlyFee,
                    sessionTimeoutMinutes = uiState.value.settings.sessionTimeoutMinutes,
                    activeAcademyId = target.id
                )
                showMessage("Switched to ${target.name}")
            }
        }
    }

    fun saveAcademyProfile(
        profile: AcademyProfileEntity,
        switchToNew: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (profile.name.isBlank()) {
            showMessage("Academy name is required", true)
            return
        }
        viewModelScope.launch {
            val savedId = repo.saveAcademyProfile(profile)
            if (switchToNew || profile.id == uiState.value.activeAcademy.id) {
                prefs.updateSettings(
                    academyName = profile.name.trim(),
                    academyContact = profile.contactNumber.trim(),
                    academyAddress = profile.address.trim(),
                    language = uiState.value.settings.language,
                    isDarkMode = uiState.value.settings.isDarkMode,
                    currency = profile.currency.trim().ifBlank { "PKR" },
                    defaultMonthlyFee = profile.defaultMonthlyFee,
                    sessionTimeoutMinutes = uiState.value.settings.sessionTimeoutMinutes,
                    activeAcademyId = savedId
                )
            }
            onSuccess()
            showMessage("Academy branding & settings saved")
        }
    }

    fun deleteAcademyProfile(profile: AcademyProfileEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteAcademyProfile(profile)
                .onSuccess {
                    val remaining = uiState.value.academyProfiles.firstOrNull { it.id != profile.id }
                    if (remaining != null && uiState.value.activeAcademy.id == profile.id) {
                        prefs.updateSettings(
                            academyName = remaining.name,
                            academyContact = remaining.contactNumber,
                            academyAddress = remaining.address,
                            language = uiState.value.settings.language,
                            isDarkMode = uiState.value.settings.isDarkMode,
                            currency = remaining.currency,
                            defaultMonthlyFee = remaining.defaultMonthlyFee,
                            sessionTimeoutMinutes = uiState.value.settings.sessionTimeoutMinutes,
                            activeAcademyId = remaining.id
                        )
                    }
                    showMessage("Removed academy profile ${profile.name}")
                }
                .onFailure {
                    showMessage(it.message ?: "Cannot delete last academy profile", true)
                }
        }
    }

    fun saveStudent(
        existingId: Long,
        fullName: String,
        fatherName: String,
        className: String,
        section: String,
        studyGroup: String,
        rollNumber: String,
        contact: String,
        parentContact: String,
        admissionDate: String,
        monthlyFeeText: String,
        address: String,
        notes: String,
        photoPath: String?,
        isActive: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (fullName.isBlank() || fatherName.isBlank() || className.isBlank() || rollNumber.isBlank()) {
            showMessage("Name, father name, class, and roll number are required", true)
            return
        }
        val fee = monthlyFeeText.toDoubleOrNull()
        if (fee == null || fee < 0) {
            showMessage("Enter a valid monthly fee", true)
            return
        }
        viewModelScope.launch {
            val state = uiState.value
            val existing = state.students.firstOrNull { it.id == existingId }
            val year = admissionDate.take(4).ifBlank { "2026" }
            var nextSeq = state.maxStudentId + 1
            var generatedCode = "ISA-$year-${nextSeq.toString().padStart(3, '0')}"
            while (existing == null && generatedCode in state.allStudentCodes) {
                nextSeq++
                generatedCode = "ISA-$year-${nextSeq.toString().padStart(3, '0')}"
            }
            val code = existing?.studentCode ?: generatedCode

            val result = repo.saveStudent(
                StudentEntity(
                    id = existingId,
                    academyId = existing?.academyId ?: state.activeAcademy.id,
                    studentCode = code,
                    fullName = fullName.trim(),
                    fatherName = fatherName.trim(),
                    photoPath = photoPath,
                    className = className.trim(),
                    section = section.trim(),
                    studyGroup = studyGroup.trim().ifBlank { "General" },
                    rollNumber = rollNumber.trim(),
                    contactNumber = contact.trim(),
                    parentContactNumber = parentContact.trim(),
                    admissionDate = admissionDate.trim(),
                    monthlyFee = fee,
                    address = address.trim(),
                    notes = notes.trim(),
                    isActive = isActive
                )
            )
            result.onSuccess {
                onSuccess()
                showMessage(if (existingId == 0L) "Student admitted ($code)" else "Student record updated")
            }.onFailure { err ->
                showMessage(err.message ?: "Unable to save student", true)
            }
        }
    }

    fun deleteStudent(student: StudentEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteStudent(student)
            showMessage("Removed ${student.fullName}")
        }
    }

    private val isoDateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
    private val isoMonthRegex = Regex("""^\d{4}-\d{2}$""")

    fun markAttendance(studentId: Long, date: String, status: AttendanceStatus) {
        touchActivity()
        if (!isoDateRegex.matches(date.trim())) {
            showMessage("Enter a valid date (YYYY-MM-DD)", true)
            return
        }
        viewModelScope.launch {
            repo.markAttendance(studentId, date.trim(), status)
        }
    }

    fun markClassAttendanceBulk(className: String, date: String, status: AttendanceStatus) {
        touchActivity()
        if (!isoDateRegex.matches(date.trim())) {
            showMessage("Enter a valid date (YYYY-MM-DD)", true)
            return
        }
        viewModelScope.launch {
            uiState.value.activeStudents
                .filter { className == "All" || it.className == className }
                .forEach { student ->
                    repo.markAttendance(student.id, date.trim(), status)
                }
            showMessage("Marked $className as ${status.name} for ${date.trim()}")
        }
    }

    fun recordFeePayment(
        student: StudentEntity,
        feeMonth: String,
        amountText: String,
        paymentDate: String,
        notes: String,
        shareReceiptPdf: Boolean = false,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (!isoMonthRegex.matches(feeMonth.trim())) {
            showMessage("Enter a valid fee month (YYYY-MM)", true)
            return
        }
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            showMessage("Enter a valid payment amount", true)
            return
        }
        viewModelScope.launch {
            val saved = repo.recordFeePayment(
                studentId = student.id,
                feeMonth = feeMonth.trim(),
                totalFee = student.monthlyFee,
                additionalPayment = amount,
                paymentDate = paymentDate.trim(),
                notes = notes
            )
            onSuccess()
            showMessage("Receipt #${saved.receiptNumber} recorded")
            if (shareReceiptPdf) {
                val pdf = pdfGenerator.generateFeeReceiptPdf(uiState.value.activeAcademy, student, saved)
                pdfGenerator.shareFile(pdf, "application/pdf", "Share Fee Receipt")
            }
        }
    }

    fun deleteFeePayment(payment: FeePaymentEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteFeePayment(payment)
            showMessage("Fee record #${payment.receiptNumber} deleted")
        }
    }

    fun shareExistingReceiptPdf(student: StudentEntity, payment: FeePaymentEntity) {
        touchActivity()
        viewModelScope.launch {
            val pdf = pdfGenerator.generateFeeReceiptPdf(uiState.value.activeAcademy, student, payment)
            pdfGenerator.shareFile(pdf, "application/pdf", "Share Fee Receipt")
        }
    }

    fun launchWhatsAppReminder(student: StudentEntity, month: String, pendingAmount: Double) {
        touchActivity()
        val academy = uiState.value.activeAcademy
        val message = buildString {
            append("*${academy.name}*\n")
            append("Assalam-o-Alaikum,\n")
            append("Fee Reminder / فیس یاددہانی\n")
            append("Student: ${student.fullName} (${student.className} • Roll #${student.rollNumber})\n")
            append("Month: $month\n")
            append("Pending Dues: ${academy.currency} ${pendingAmount.toInt()}\n")
            append("براہ کرم واجب الادا فیس جلد جمع کروائیں۔ شکریہ!\n")
            append("Please clear the pending dues at your earliest convenience. Thank you.")
        }
        openWhatsAppWithText(student, message)
    }

    fun launchWhatsAppAbsenceAlert(student: StudentEntity, date: String) {
        touchActivity()
        val academy = uiState.value.activeAcademy
        val message = buildString {
            append("*${academy.name}*\n")
            append("Assalam-o-Alaikum,\n")
            append("Attendance Alert / حاضری کی اطلاع\n")
            append("Your child *${student.fullName}* (${student.className} • Roll #${student.rollNumber}) was marked *ABSENT* on $date.\n")
            append("آپ کا بچہ آج ($date) اکیڈمی سے غیر حاضر تھا۔ براہ کرم خیریت سے مطلع فرمائیں۔\n")
            append("Kindly inform the academy office if on leave.")
        }
        openWhatsAppWithText(student, message)
    }

    fun launchWhatsAppFeeReceipt(student: StudentEntity, payment: FeePaymentEntity) {
        touchActivity()
        val academy = uiState.value.activeAcademy
        val message = buildString {
            append("*${academy.name}*\n")
            append("Assalam-o-Alaikum,\n")
            append("Official Fee Receipt / فیس رسید\n")
            append("Receipt #: ${payment.receiptNumber}\n")
            append("Student: ${student.fullName} (${student.className})\n")
            append("Month: ${payment.feeMonth}  |  Date: ${payment.paymentDate}\n")
            append("Paid Amount: ${academy.currency} ${payment.amountPaid.toInt()}\n")
            append("Remaining Balance: ${academy.currency} ${payment.remainingBalance.toInt()}\n")
            append("فیس موصول ہو گئی ہے۔ آپ کے تعاون کا شکریہ!")
        }
        openWhatsAppWithText(student, message)
    }

    fun shareResultSummaryViaWhatsApp(exam: ExamEntity, student: StudentEntity, rank: Int) {
        touchActivity()
        val state = uiState.value
        val academy = state.activeAcademy
        val subs = state.subjects.filter { it.examId == exam.id }
        val studentMarks = state.marks.filter { it.examId == exam.id && it.studentId == student.id }
        val maxTot = subs.sumOf { it.totalMarks }
        val obtTot = subs.sumOf { sub -> studentMarks.firstOrNull { it.subjectId == sub.id }?.obtainedMarks ?: 0.0 }
        val pct = if (maxTot > 0) (obtTot / maxTot) * 100.0 else 0.0
        val grade = gradeFor(pct, academy)
        val passed = pct >= academy.passingPercentage
        val rankStr = PdfReportGenerator.ordinalRank(rank)

        val message = buildString {
            append("*${academy.name} — Result Card*\n")
            append("Exam: ${exam.title} (${exam.examDate})\n")
            append("Student: ${student.fullName} (Roll #${student.rollNumber} • ${student.className})\n")
            append("----------------------------\n")
            subs.forEach { sub ->
                val obt = studentMarks.firstOrNull { it.subjectId == sub.id }?.obtainedMarks ?: 0.0
                val obtLabel = if (obt % 1.0 == 0.0) "${obt.toInt()}" else "%.1f".format(obt)
                append("• ${sub.subjectName}: $obtLabel / ${sub.totalMarks.toInt()}\n")
            }
            append("----------------------------\n")
            append("Total: ${"%.1f".format(obtTot)} / ${maxTot.toInt()} (${"%.1f".format(pct)}%)\n")
            append("Grade: $grade  |  Rank: $rankStr  |  ${if (passed) "PASS" else "FAIL"}\n")
            append("نتیجہ کارڈ جاری کر دیا گیا ہے۔")
        }
        openWhatsAppWithText(student, message)
    }

    private fun openWhatsAppWithText(student: StudentEntity, message: String) {
        val phone = (student.parentContactNumber.ifBlank { student.contactNumber })
            .replace(Regex("[^0-9+]"), "")
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = if (phone.isNotBlank()) {
            Uri.parse("https://wa.me/${phone.trimStart('+')}?text=$encoded")
        } else {
            Uri.parse("https://wa.me/?text=$encoded")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(intent) }
            .onFailure { showMessage("WhatsApp or browser not available", true) }
    }

    fun createExam(
        title: String,
        examType: ExamType,
        date: String,
        className: String,
        section: String,
        studyGroup: String,
        isUpcoming: Boolean,
        subjects: List<Pair<String, Double>>,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (title.isBlank() || className.isBlank() || subjects.isEmpty()) {
            showMessage("Exam title, class, and at least one subject required", true)
            return
        }
        viewModelScope.launch {
            repo.saveExamWithSubjects(
                ExamEntity(
                    academyId = uiState.value.activeAcademy.id,
                    title = title.trim(),
                    examType = examType,
                    examDate = date.trim(),
                    className = className.trim(),
                    section = section.trim(),
                    studyGroup = studyGroup.trim().ifBlank { "General" },
                    isUpcoming = isUpcoming
                ),
                subjects
            )
            onSuccess()
            showMessage("Examination created")
        }
    }

    fun addSubjectToExam(
        examId: Long,
        subjectName: String,
        maxMarksText: String,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        val max = maxMarksText.toDoubleOrNull()
        if (subjectName.isBlank() || max == null || max <= 0) {
            showMessage("Valid subject name and total marks required", true)
            return
        }
        viewModelScope.launch {
            repo.addExamSubject(examId, subjectName, max)
            onSuccess()
            showMessage("Subject added")
        }
    }

    fun saveExamMark(examId: Long, subjectId: Long, studentId: Long, obtainedText: String, maxMarks: Double) {
        touchActivity()
        if (obtainedText.isBlank()) {
            viewModelScope.launch {
                repo.deleteMark(examId, subjectId, studentId)
            }
            return
        }
        if (obtainedText.trim() == ".") return
        val obt = obtainedText.toDoubleOrNull()
        if (obt == null) {
            showMessage("Enter a numeric mark", true)
            return
        }
        if (obt < 0 || obt > maxMarks) {
            showMessage("Marks must be between 0 and ${maxMarks.toInt()}", true)
            return
        }
        viewModelScope.launch {
            repo.saveMark(examId, subjectId, studentId, obt)
        }
    }

    fun saveExamRemark(examId: Long, studentId: Long, remarks: String) {
        touchActivity()
        viewModelScope.launch {
            repo.saveExamRemark(examId, studentId, remarks)
            showMessage("Teacher remarks saved")
        }
    }

    fun deleteExam(exam: ExamEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteExam(exam)
            showMessage("Examination deleted")
        }
    }

    fun saveClassSubjectTemplate(
        id: Long,
        className: String,
        studyGroup: String,
        subjectName: String,
        maxMarksText: String,
        isCompulsory: Boolean,
        onSuccess: () -> Unit = {},
        courseCode: String = ""
    ) {
        touchActivity()
        val max = maxMarksText.toDoubleOrNull()
        if (className.isBlank() || subjectName.isBlank() || max == null || max <= 0) {
            showMessage("Valid class, subject name, and total marks required", true)
            return
        }
        viewModelScope.launch {
            repo.saveClassSubject(
                ClassSubjectTemplateEntity(
                    id = id,
                    academyId = uiState.value.activeAcademy.id,
                    className = className.trim(),
                    studyGroup = studyGroup.trim().ifBlank { "General" },
                    subjectName = subjectName.trim(),
                    maxMarks = max,
                    isCompulsory = isCompulsory,
                    courseCode = courseCode.trim()
                )
            )
            onSuccess()
            showMessage("Subject curriculum saved")
        }
    }

    fun saveStaffMember(
        displayName: String,
        username: String,
        role: UserRole,
        pinOrPassword: String,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (displayName.isBlank() || username.isBlank()) {
            showMessage("Staff name and username are required", true)
            return
        }
        if (pinOrPassword.isNotBlank() && pinOrPassword.length < 4) {
            showMessage("Staff passcode must be at least 4 characters (or leave blank for default)", true)
            return
        }
        viewModelScope.launch {
            val cleanUsername = username.trim().lowercase().replace(" ", "_")
            if (cleanUsername == "admin") {
                showMessage("Username 'admin' is reserved for primary administrator", true)
                return@launch
            }
            val salt = PasswordHasher.generateSalt()
            val secret = pinOrPassword.ifBlank { "1234" }
            val hash = PasswordHasher.hashSecret(secret, salt)
            repo.ensureUserAccount(
                UserAccountEntity(
                    id = 0L,
                    username = cleanUsername,
                    displayName = displayName.trim(),
                    role = role,
                    passwordHash = hash,
                    passwordSalt = salt,
                    isActive = true
                )
            )
            onSuccess()
            showMessage("Added ${displayName.trim()} (${role.name})")
        }
    }

    fun deleteStaffMember(user: UserAccountEntity) {
        touchActivity()
        if (user.id == 1L) {
            showMessage("Primary administrator account cannot be removed", true)
            return
        }
        viewModelScope.launch {
            repo.deleteStaffMember(user.id)
            showMessage("Removed ${user.displayName}")
        }
    }

    fun saveStaffBiodata(
        existingId: Long,
        name: String,
        fatherOrHusbandName: String,
        cnic: String,
        phoneNumber: String,
        whatsappNumber: String,
        email: String,
        address: String,
        qualification: String,
        specialization: String,
        designation: String,
        assignedSubjects: String,
        assignedClasses: String,
        joiningDate: String,
        monthlySalaryText: String,
        salaryType: String,
        status: String,
        notes: String,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (name.isBlank()) {
            showMessage("Staff full name is required", true)
            return
        }
        val cleanSalaryText = monthlySalaryText.trim()
        val parsedSalary = if (cleanSalaryText.isBlank()) 0.0 else cleanSalaryText.toDoubleOrNull()
        if (parsedSalary == null || parsedSalary < 0.0) {
            showMessage("Enter a valid monthly salary amount", true)
            return
        }
        viewModelScope.launch {
            val state = uiState.value
            val existing = state.staffMembers.firstOrNull { it.id == existingId }
            val entity = StaffEntity(
                id = existingId,
                academyId = existing?.academyId ?: state.activeAcademy.id,
                name = name.trim(),
                fatherOrHusbandName = fatherOrHusbandName.trim(),
                cnic = cnic.trim(),
                phoneNumber = phoneNumber.trim(),
                whatsappNumber = whatsappNumber.trim(),
                email = email.trim(),
                address = address.trim(),
                qualification = qualification.trim(),
                specialization = specialization.trim(),
                designation = designation.trim().ifBlank { "Teacher" },
                assignedSubjects = assignedSubjects.trim(),
                assignedClasses = assignedClasses.trim(),
                joiningDate = joiningDate.trim().ifBlank { state.todayDate },
                monthlySalary = parsedSalary,
                salaryType = salaryType.trim().ifBlank { "Fixed Monthly" },
                status = status.trim().ifBlank { "Active" },
                notes = notes.trim(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repo.saveStaff(entity)
            onSuccess()
            showMessage(
                if (existingId == 0L) "Added ${entity.name} to Staff Directory"
                else "Updated ${entity.name}'s biodata"
            )
        }
    }

    fun deleteStaffBiodata(staff: StaffEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteStaff(staff)
            showMessage("Removed ${staff.name} from staff records")
        }
    }

    fun exportStaffBiodataPdf(staff: StaffEntity) = exportPdf {
        pdfGenerator.generateStaffBiodataPdf(uiState.value.activeAcademy, staff)
    }

    fun dialStaffPhone(phone: String) {
        touchActivity()
        val cleaned = phone.trim().replace(Regex("[^0-9+]"), "")
        if (cleaned.isBlank()) {
            showMessage("No phone number recorded for this staff member", true)
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(intent) }
            .onFailure { showMessage("Unable to open phone dialer", true) }
    }

    fun openStaffWhatsApp(staff: StaffEntity) {
        touchActivity()
        val rawNumber = staff.whatsappNumber.ifBlank { staff.phoneNumber }
        val digits = rawNumber.replace(Regex("[^0-9+]"), "").trimStart('+')
        if (digits.isBlank()) {
            showMessage("No WhatsApp or phone number recorded for ${staff.name}", true)
            return
        }
        val academy = uiState.value.activeAcademy
        val message = URLEncoder.encode(
            "Assalam-o-Alaikum ${staff.name},\nMessage from ${academy.name}.",
            "UTF-8"
        )
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$message")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(intent) }
            .onFailure { showMessage("WhatsApp or browser not available", true) }
    }

    fun markStaffAttendance(
        staff: StaffEntity,
        date: String,
        status: AttendanceStatus,
        remarks: String = "",
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (!isoDateRegex.matches(date.trim())) {
            showMessage("Enter a valid date (YYYY-MM-DD)", true)
            return
        }
        viewModelScope.launch {
            repo.markStaffAttendance(
                staffId = staff.id,
                date = date.trim(),
                status = status,
                remarks = remarks.trim()
            )
            onSuccess()
            showMessage("Marked ${staff.name} as ${status.name} for ${date.trim()}")
        }
    }

    fun deleteClassSubjectTemplate(item: ClassSubjectTemplateEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteClassSubject(item)
            showMessage("Removed ${item.subjectName}")
        }
    }

    fun loadPunjabPresetForClass(className: String, studyGroup: String) {
        touchActivity()
        viewModelScope.launch {
            repo.resetPunjabTemplatesForClass(uiState.value.activeAcademy.id, className, studyGroup)
            showMessage("Punjab curriculum templates loaded for $className ($studyGroup)")
        }
    }

    fun saveStudyPlan(
        id: Long,
        period: StudyPlanPeriod,
        className: String,
        studentId: Long?,
        subjectName: String,
        chapter: String,
        title: String,
        description: String,
        deadline: String,
        priority: TaskPriority,
        isCompleted: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (title.isBlank() || className.isBlank() || subjectName.isBlank()) {
            showMessage("Task title, class, and subject are required", true)
            return
        }
        viewModelScope.launch {
            repo.saveStudyPlan(
                StudyPlanEntity(
                    id = id,
                    academyId = uiState.value.activeAcademy.id,
                    period = period,
                    className = className.trim(),
                    studentId = studentId,
                    subjectName = subjectName.trim(),
                    chapter = chapter.trim(),
                    title = title.trim(),
                    description = description.trim(),
                    deadline = deadline.trim(),
                    priority = priority,
                    isCompleted = isCompleted
                )
            )
            onSuccess()
            showMessage(if (id == 0L) "Study plan added" else "Study plan updated")
        }
    }

    fun toggleStudyPlanCompleted(plan: StudyPlanEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.saveStudyPlan(plan.copy(isCompleted = !plan.isCompleted))
        }
    }

    fun deleteStudyPlan(plan: StudyPlanEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteStudyPlan(plan)
            showMessage("Study task deleted")
        }
    }

    fun saveTimetableEntry(
        id: Long,
        className: String,
        dayOfWeek: String,
        subjectName: String,
        teacherName: String,
        startTime: String,
        endTime: String,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (className.isBlank() || subjectName.isBlank() || teacherName.isBlank() || startTime.isBlank()) {
            showMessage("All timetable fields are required", true)
            return
        }
        viewModelScope.launch {
            repo.saveTimetableEntry(
                TimetableEntryEntity(
                    id = id,
                    academyId = uiState.value.activeAcademy.id,
                    className = className.trim(),
                    dayOfWeek = dayOfWeek,
                    subjectName = subjectName.trim(),
                    teacherName = teacherName.trim(),
                    startTime = startTime.trim(),
                    endTime = endTime.trim()
                )
            )
            onSuccess()
            showMessage("Timetable entry saved")
        }
    }

    fun deleteTimetableEntry(entry: TimetableEntryEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteTimetableEntry(entry)
            showMessage("Timetable entry removed")
        }
    }

    fun saveNotice(
        id: Long,
        title: String,
        body: String,
        category: NoticeCategory,
        onSuccess: () -> Unit = {}
    ) {
        touchActivity()
        if (title.isBlank() || body.isBlank()) {
            showMessage("Title and message are required", true)
            return
        }
        viewModelScope.launch {
            repo.saveNotice(
                NoticeEntity(
                    id = id,
                    academyId = uiState.value.activeAcademy.id,
                    title = title.trim(),
                    body = body.trim(),
                    category = category
                )
            )
            onSuccess()
            showMessage("Notice published")
        }
    }

    fun deleteNotice(notice: NoticeEntity) {
        touchActivity()
        viewModelScope.launch {
            repo.deleteNotice(notice)
            showMessage("Notice deleted")
        }
    }

    fun exportAndShareBackup() {
        touchActivity()
        viewModelScope.launch {
            exportingPdf.value = true
            try {
                val (file, summary) = withContext(Dispatchers.IO) { backupManager.exportBackupJson() }
                showMessage("Backup saved (${summary.studentCount} students, ${summary.studyPlanCount} study plans)")
                pdfGenerator.shareFile(file, "application/json", "Export Academy Backup (JSON)")
            } catch (t: Throwable) {
                showMessage(t.message ?: "Backup failed", true)
            } finally {
                exportingPdf.value = false
            }
        }
    }

    fun exportAndShareBackupZip() {
        touchActivity()
        viewModelScope.launch {
            exportingPdf.value = true
            try {
                val (file, summary) = withContext(Dispatchers.IO) { backupManager.exportBackupZip() }
                showMessage("ZIP Backup saved (${summary.studentCount} students)")
                pdfGenerator.shareFile(file, "application/zip", "Share EMS v7.0 Backup (ZIP)")
            } catch (t: Throwable) {
                showMessage(t.message ?: "ZIP Backup failed", true)
            } finally {
                exportingPdf.value = false
            }
        }
    }

    fun inspectBackupForConfirmation(jsonContent: String) {
        touchActivity()
        runCatching { backupManager.inspectBackup(jsonContent) }
            .onSuccess { summary -> pendingRestore.value = jsonContent to summary }
            .onFailure { showMessage(it.message ?: "Invalid backup file", true) }
    }

    fun inspectBackupBytes(rawBytes: ByteArray) {
        touchActivity()
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val json = backupManager.readBackupPayload(rawBytes)
                    val summary = backupManager.inspectBackup(json)
                    json to summary
                }
            }.onSuccess { pair ->
                pendingRestore.value = pair
            }.onFailure {
                showMessage(it.message ?: "Invalid JSON or ZIP backup file", true)
            }
        }
    }

    fun cancelRestore() {
        pendingRestore.value = null
    }

    fun confirmRestore() {
        val json = pendingRestore.value?.first ?: return
        pendingRestore.value = null
        viewModelScope.launch {
            runCatching { backupManager.restoreFromJson(json) }
                .onSuccess { summary ->
                    showMessage("Restored ${summary.academyCount} academies, ${summary.studentCount} students, ${summary.studyPlanCount} plans")
                }
                .onFailure { showMessage(it.message ?: "Restore failed", true) }
        }
    }

    fun updatePreferences(language: String, darkMode: Boolean, timeoutText: String) {
        touchActivity()
        val timeout = (timeoutText.toIntOrNull() ?: 10).coerceIn(1, 120)
        val academy = uiState.value.activeAcademy
        viewModelScope.launch {
            prefs.updateSettings(
                academyName = academy.name,
                academyContact = academy.contactNumber,
                academyAddress = academy.address,
                language = language,
                isDarkMode = darkMode,
                currency = academy.currency,
                defaultMonthlyFee = academy.defaultMonthlyFee,
                sessionTimeoutMinutes = timeout,
                activeAcademyId = academy.id
            )
            showMessage("App preferences updated")
        }
    }

    fun toggleLanguage() {
        touchActivity()
        val next = if (uiState.value.settings.language == "ur") "en" else "ur"
        viewModelScope.launch { prefs.setLanguage(next) }
    }

    fun toggleDarkMode() {
        touchActivity()
        viewModelScope.launch { prefs.setDarkMode(!uiState.value.settings.isDarkMode) }
    }

    fun exportStudentListPdf() = exportPdf {
        pdfGenerator.generateStudentListPdf(uiState.value.activeAcademy, uiState.value.students)
    }

    fun exportStudentProfilePdf(student: StudentEntity) = exportPdf {
        val state = uiState.value
        val att = state.attendance.filter { it.studentId == student.id }
        val fees = state.fees.filter { it.studentId == student.id }
        val examRows = state.exams.mapNotNull { ex ->
            val subs = state.subjects.filter { it.examId == ex.id }
            val marks = state.marks.filter { it.examId == ex.id && it.studentId == student.id }
            if (subs.isEmpty() || marks.isEmpty()) null
            else Triple(ex.title, marks.sumOf { it.obtainedMarks }, subs.sumOf { it.totalMarks })
        }
        val report = state.computeStudentPerformance(student.id)
        pdfGenerator.generateStudentProfilePdf(
            state.activeAcademy,
            student,
            att,
            fees,
            examRows,
            report.strengths,
            report.improvementAreas
        )
    }

    fun exportAttendancePdf(date: String) = exportPdf {
        val state = uiState.value
        val map = state.attendance.filter { it.date == date }.associateBy { it.studentId }
        val rows = state.activeStudents.map { it to map[it.id]?.status }
        pdfGenerator.generateAttendanceReportPdf(state.activeAcademy, date, rows)
    }

    fun exportCollectionReportPdf(month: String) = exportPdf {
        val state = uiState.value
        val monthFees = state.fees.filter { it.feeMonth == month }
        val lines = monthFees.map { f ->
            val name = state.students.firstOrNull { it.id == f.studentId }?.fullName ?: "Student #${f.studentId}"
            "${f.paymentDate}  |  $name  |  Paid: ${state.activeAcademy.currency} ${f.amountPaid.toInt()}  |  Bal: ${f.remainingBalance.toInt()}  |  #${f.receiptNumber}"
        }.ifEmpty { listOf("No fee payments recorded for $month.") }
        pdfGenerator.generateFeeReportPdf(state.activeAcademy, "Fee Collection Report", month, lines)
    }

    fun exportPendingFeeReportPdf(month: String) = exportPdf {
        val state = uiState.value
        val lines = state.activeStudents.mapNotNull { s ->
            val paid = state.fees.firstOrNull { it.studentId == s.id && it.feeMonth == month }?.amountPaid ?: 0.0
            val pending = (s.monthlyFee - paid).coerceAtLeast(0.0)
            if (pending <= 0) null
            else "${s.fullName} (${s.className} - Roll #${s.rollNumber})  |  Pending: ${state.activeAcademy.currency} ${pending.toInt()}  |  Parent: ${s.parentContactNumber}"
        }.ifEmpty { listOf("No pending fees for $month.") }
        pdfGenerator.generateFeeReportPdf(state.activeAcademy, "Pending Fee Report", month, lines)
    }

    fun exportExamReportPdf(exam: ExamEntity) = exportPdf {
        val state = uiState.value
        val subs = state.subjects.filter { it.examId == exam.id }
        val classStudents = state.students.filter {
            it.className == exam.className && (exam.section.isBlank() || it.section.equals(exam.section, ignoreCase = true))
        }
        val ranked = classStudents.map { s ->
            val mMap = state.marks.filter { it.examId == exam.id && it.studentId == s.id }
                .associate { it.subjectId to it.obtainedMarks }
            val totalObt = subs.sumOf { mMap[it.id] ?: 0.0 }
            Triple(s, mMap, totalObt)
        }.sortedByDescending { it.third }
            .mapIndexed { idx, (s, map, _) -> Triple(s, map, idx + 1) }
        pdfGenerator.generateExamResultPdf(state.activeAcademy, exam, subs, ranked)
    }

    private fun computeExamClassAveragePct(state: AcademyUiState, exam: ExamEntity): Double? {
        val subs = state.subjects.filter { it.examId == exam.id }
        val maxTot = subs.sumOf { it.totalMarks }
        if (subs.isEmpty() || maxTot <= 0) return null
        val classStudents = state.students.filter {
            it.className == exam.className && (exam.section.isBlank() || it.section.equals(exam.section, ignoreCase = true))
        }
        val pcts = classStudents.mapNotNull { st ->
            val stMarks = state.marks.filter { it.examId == exam.id && it.studentId == st.id }
            if (stMarks.isEmpty()) null else (subs.sumOf { s -> stMarks.firstOrNull { it.subjectId == s.id }?.obtainedMarks ?: 0.0 } / maxTot) * 100.0
        }
        return if (pcts.isEmpty()) null else pcts.average()
    }

    fun exportResultCardPdf(exam: ExamEntity, student: StudentEntity, rank: Int) = exportPdf {
        val state = uiState.value
        val subs = state.subjects.filter { it.examId == exam.id }
        val studentMarks = state.marks.filter { it.examId == exam.id && it.studentId == student.id }
        val remark = state.remarks.firstOrNull { it.examId == exam.id && it.studentId == student.id }?.remarks.orEmpty()
        val classAvg = computeExamClassAveragePct(state, exam)
        pdfGenerator.generateIndividualResultCardPdf(
            state.activeAcademy, exam, student, subs, studentMarks, rank, remark, classAvg
        )
    }

    fun shareResultCardViaWhatsApp(exam: ExamEntity, student: StudentEntity, rank: Int) {
        touchActivity()
        viewModelScope.launch {
            exportingPdf.value = true
            try {
                val state = uiState.value
                val subs = state.subjects.filter { it.examId == exam.id }
                val studentMarks = state.marks.filter { it.examId == exam.id && it.studentId == student.id }
                val remark = state.remarks.firstOrNull { it.examId == exam.id && it.studentId == student.id }?.remarks.orEmpty()
                val classAvg = computeExamClassAveragePct(state, exam)
                val pdf = withContext(Dispatchers.IO) {
                    pdfGenerator.generateIndividualResultCardPdf(
                        state.activeAcademy, exam, student, subs, studentMarks, rank, remark, classAvg
                    )
                }
                val maxTot = subs.sumOf { it.totalMarks }
                val obtTot = subs.sumOf { s -> studentMarks.firstOrNull { it.subjectId == s.id }?.obtainedMarks ?: 0.0 }
                val pct = if (maxTot > 0) (obtTot / maxTot) * 100.0 else 0.0
                val grade = gradeFor(pct, state.activeAcademy)
                val rankStr = PdfReportGenerator.ordinalRank(rank)
                val msg = buildString {
                    append("${state.activeAcademy.name} — Detailed Marks Certificate\n")
                    append("Student: ${student.fullName} (Roll #${student.rollNumber})\n")
                    append("Exam: ${exam.title} (${exam.examDate})\n")
                    append("Score: ${"%.1f".format(obtTot)} / ${maxTot.toInt()} (${"%.1f".format(pct)}% • Grade $grade • Rank $rankStr)\n")
                    if (student.parentContactNumber.isNotBlank()) {
                        append("Parent Contact: ${student.parentContactNumber}\n")
                    }
                    append("Please find the official DMC PDF attached.")
                }
                pdfGenerator.sharePdfViaWhatsAppOrChooser(
                    pdf,
                    msg,
                    "Share Result Card PDF to WhatsApp (${student.parentContactNumber.ifBlank { student.fullName }})"
                )
            } catch (t: Throwable) {
                showMessage(t.message ?: "Unable to share result PDF", true)
            } finally {
                exportingPdf.value = false
            }
        }
    }

    fun exportTimetablePdf(className: String) = exportPdf {
        val state = uiState.value
        val entries = state.timetable.filter { className == "All" || it.className == className }
        pdfGenerator.generateTimetablePdf(state.activeAcademy, className, entries)
    }

    private fun exportPdf(builder: () -> File) {
        touchActivity()
        viewModelScope.launch {
            exportingPdf.value = true
            try {
                val file = withContext(Dispatchers.IO) { builder() }
                pdfGenerator.shareFile(file, "application/pdf", "Share PDF Report")
            } catch (t: Throwable) {
                showMessage(t.message ?: "PDF generation failed", true)
            } finally {
                exportingPdf.value = false
            }
        }
    }

    companion object {
        fun gradeFor(pct: Double, academy: AcademyProfileEntity? = null): String =
            PdfReportGenerator.gradeForPercentage(pct, academy)
    }
}
