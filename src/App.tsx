import { useEffect, useMemo, useRef, useState } from 'react';
import {
  LayoutDashboard,
  Users,
  CheckCircle2,
  Wallet,
  BarChart3,
  BookOpenCheck,
  GraduationCap,
  CalendarDays,
  Megaphone,
  Briefcase,
  FileText,
  Settings,
  Info,
  Smartphone,
  Sun,
  Moon,
  Languages,
  LogOut,
  Menu,
  X,
} from 'lucide-react';
import {
  DEFAULT_SETTINGS,
  FullDbState,
  createDefaultAcademyProfile,
  deleteAcademyProfileDb,
  deleteClassSubjectDb,
  deleteExamCascadeDb,
  deleteNoticeDb,
  deleteStaffCascadeDb,
  deleteStudentCascadeDb,
  deleteStudyPlanDb,
  deleteTimetableEntryDb,
  deleteUserAccountDb,
  exportSnapshotDb,
  loadFullDatabase,
  restoreSnapshotDb,
  saveAcademyProfileDb,
  saveClassSubjectDb,
  saveClassSubjectsBatchDb,
  saveExamDb,
  saveExamSubjectDb,
  saveNoticeDb,
  saveSettingsDb,
  saveStaffMemberDb,
  saveStudentDb,
  saveStudyPlanDb,
  saveTimetableEntryDb,
  saveUserAccountDb,
  upsertAttendanceDb,
  upsertExamMarkDb,
  upsertExamRemarkDb,
  upsertFeePaymentDb,
  upsertStaffAttendanceDb,
} from './db/academyDb';
import { TRANSLATIONS } from './i18n/translations';
import {
  AcademyProfile,
  AcademySettings,
  AcademySnapshot,
  AttendanceStatus,
  ClassSubjectTemplate,
  ExamType,
  FeePayment,
  Notice,
  StaffMember,
  Student,
  StudyPlan,
  TimetableEntry,
  UserRole,
} from './types/academy';
import { generateSalt, hashSecret, verifySecret } from './utils/crypto';
import {
  RecoveryMethod,
  RecoveryRateLimitState,
  createInitialRateLimitState,
  createRecoveryKeyCredentials,
  createRecoveryQuestionCredentials,
  getRateLimitRemainingSeconds,
  hasConfiguredRecoveryKey,
  hasConfiguredRecoveryQuestion,
  recordRecoveryFailure,
  validatePasswordInput,
  validateRecoveryQuestionInput,
  verifyRecoveryProof,
} from './utils/recovery';
import { buildAllPunjabTemplates, defaultSubjectsFor } from './utils/punjabCurriculum';
import { AuthGate } from './components/AuthGate';
import { DashboardView } from './components/DashboardView';
import { StudentsView } from './components/StudentsView';
import { StudentProfileView } from './components/StudentProfileView';
import { AttendanceView } from './components/AttendanceView';
import { FeesView } from './components/FeesView';
import { ExamsResultsView } from './components/ExamsResultsView';
import { StudyPlannerView } from './components/StudyPlannerView';
import { ClassSubjectsView } from './components/ClassSubjectsView';
import { NoticesView, ReportsView, TimetableView } from './components/TimetableNoticesReportsView';
import { StaffScreen } from './components/StaffScreen';
import { SettingsView } from './components/SettingsView';
import { AboutEmsView } from './components/AboutEmsView';
import { AndroidProjectHub } from './components/AndroidProjectHub';

type NavKey =
  | 'dashboard'
  | 'students'
  | 'attendance'
  | 'fees'
  | 'results'
  | 'studyPlanner'
  | 'classSubjects'
  | 'timetable'
  | 'notices'
  | 'staff'
  | 'reports'
  | 'settings'
  | 'aboutEms'
  | 'android';

export default function App() {
  const [db, setDb] = useState<FullDbState | null>(null);
  const [unlocked, setUnlocked] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);
  const [authSuccessNotice, setAuthSuccessNotice] = useState<string | null>(null);
  const [setupRecoveryKeyReveal, setSetupRecoveryKeyReveal] = useState<string | null>(null);
  const [activeNav, setActiveNav] = useState<NavKey>('dashboard');
  const [selectedStudentId, setSelectedStudentId] = useState<number | null>(null);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const lastActivityRef = useRef<number>(Date.now());
  const recoveryVerificationRef = useRef<{ method: RecoveryMethod; verifiedAt: number } | null>(null);
  const recoveryRateLimitRef = useRef<RecoveryRateLimitState>(createInitialRateLimitState());

  async function refreshDb() {
    const loaded = await loadFullDatabase();
    setDb(loaded);
  }

  useEffect(() => {
    refreshDb();
  }, []);

  const settings = db?.settings ?? DEFAULT_SETTINGS;
  const activeAcademy: AcademyProfile = useMemo(() => {
    const profiles = db?.academyProfiles ?? [];
    return (
      profiles.find((p) => p.id === settings.activeAcademyId) ??
      profiles[0] ??
      createDefaultAcademyProfile(settings)
    );
  }, [db?.academyProfiles, settings]);

  const effectiveSettings: AcademySettings = useMemo(
    () => ({
      ...settings,
      activeAcademyId: activeAcademy.id,
      academyName: activeAcademy.name,
      academyContact: activeAcademy.contactNumber,
      academyAddress: activeAcademy.address,
      whatsappNumber: activeAcademy.whatsappNumber,
      pdfHeaderNote: activeAcademy.pdfHeaderNote,
      logoDataUrl: activeAcademy.logoDataUrl,
      profileImageDataUrl: activeAcademy.profileImageDataUrl,
      primaryColor: activeAcademy.primaryColor,
      secondaryColor: activeAcademy.secondaryColor,
      currency: activeAcademy.currency,
      defaultMonthlyFee: activeAcademy.defaultMonthlyFee,
      passingPercentage: activeAcademy.passingPercentage,
      gradeAPlusThreshold: activeAcademy.gradeAPlusThreshold,
      gradeAThreshold: activeAcademy.gradeAThreshold,
      gradeBThreshold: activeAcademy.gradeBThreshold,
      gradeCThreshold: activeAcademy.gradeCThreshold,
      gradeDThreshold: activeAcademy.gradeDThreshold,
    }),
    [settings, activeAcademy]
  );

  const t = TRANSLATIONS[settings.language];

  useEffect(() => {
    document.documentElement.classList.toggle('dark', settings.isDarkMode);
    document.documentElement.dir = settings.language === 'ur' ? 'rtl' : 'ltr';
    document.documentElement.lang = settings.language;
  }, [settings.isDarkMode, settings.language]);

  useEffect(() => {
    if (!unlocked) return;
    const touch = () => {
      lastActivityRef.current = Date.now();
    };
    window.addEventListener('pointerdown', touch);
    window.addEventListener('keydown', touch);

    const timer = setInterval(() => {
      const limitMs = Math.max(1, settings.sessionTimeoutMinutes) * 60_000;
      if (Date.now() - lastActivityRef.current > limitMs) {
        setUnlocked(false);
      }
    }, 15_000);

    return () => {
      window.removeEventListener('pointerdown', touch);
      window.removeEventListener('keydown', touch);
      clearInterval(timer);
    };
  }, [unlocked, settings.sessionTimeoutMinutes]);

  const navItems = useMemo(
    () => [
      { key: 'dashboard' as const, label: t.nav.dashboard, icon: LayoutDashboard },
      { key: 'students' as const, label: t.nav.students, icon: Users },
      { key: 'attendance' as const, label: t.nav.attendance, icon: CheckCircle2 },
      { key: 'fees' as const, label: t.nav.fees, icon: Wallet },
      { key: 'results' as const, label: t.nav.results, icon: BarChart3 },
      { key: 'studyPlanner' as const, label: t.nav.studyPlanner, icon: BookOpenCheck },
      { key: 'classSubjects' as const, label: t.nav.curriculumSubjects, icon: GraduationCap },
      { key: 'timetable' as const, label: t.nav.timetable, icon: CalendarDays },
      { key: 'notices' as const, label: t.nav.notices, icon: Megaphone },
      { key: 'staff' as const, label: t.nav.staff, icon: Briefcase },
      { key: 'reports' as const, label: t.nav.reports, icon: FileText },
      { key: 'settings' as const, label: t.nav.settings, icon: Settings },
      { key: 'aboutEms' as const, label: t.nav.aboutEms, icon: Info },
      { key: 'android' as const, label: t.nav.androidHub, icon: Smartphone },
    ],
    [t]
  );

  // Scoped data slices strictly isolated by activeAcademy.id
  const scoped = useMemo(() => {
    if (!db) {
      return {
        students: [] as Student[],
        attendance: [] as FullDbState['attendance'],
        fees: [] as FullDbState['fees'],
        exams: [] as FullDbState['exams'],
        subjects: [] as FullDbState['subjects'],
        marks: [] as FullDbState['marks'],
        examRemarks: [] as FullDbState['examRemarks'],
        classSubjects: [] as FullDbState['classSubjects'],
        studyPlans: [] as FullDbState['studyPlans'],
        timetable: [] as FullDbState['timetable'],
        notices: [] as FullDbState['notices'],
        staffMembers: [] as FullDbState['staffMembers'],
        staffAttendance: [] as FullDbState['staffAttendance'],
      };
    }
    const aid = activeAcademy.id;
    const students = db.students.filter((s) => (s.academyId ?? aid) === aid);
    const studentIds = new Set(students.map((s) => s.id));
    const exams = db.exams.filter((e) => (e.academyId ?? aid) === aid);
    const examIds = new Set(exams.map((e) => e.id));
    const staffMembers = db.staffMembers.filter((st) => (st.academyId ?? aid) === aid);
    const staffIds = new Set(staffMembers.map((st) => st.id));

    return {
      students,
      attendance: db.attendance.filter((a) => studentIds.has(a.studentId)),
      fees: db.fees.filter((f) => studentIds.has(f.studentId)),
      exams,
      subjects: db.subjects.filter((s) => examIds.has(s.examId)),
      marks: db.marks.filter((m) => examIds.has(m.examId) && studentIds.has(m.studentId)),
      examRemarks: db.examRemarks.filter((r) => examIds.has(r.examId) && studentIds.has(r.studentId)),
      classSubjects: db.classSubjects.filter((c) => c.academyId === aid),
      studyPlans: db.studyPlans.filter((p) => p.academyId === aid),
      timetable: db.timetable.filter((tEntry) => (tEntry.academyId ?? aid) === aid),
      notices: db.notices.filter((n) => (n.academyId ?? aid) === aid),
      staffMembers,
      staffAttendance: db.staffAttendance.filter((a) => staffIds.has(a.staffId)),
    };
  }, [db, activeAcademy.id]);

  if (!db) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center bg-[#f4f7fc] dark:bg-[#040711] relative overflow-hidden gap-4 px-4">
        <div className="pointer-events-none fixed -top-28 -start-24 w-80 h-80 rounded-full bg-indigo-400/25 dark:bg-indigo-600/28 blur-3xl spatial-orb-1" />
        <div className="pointer-events-none fixed -bottom-28 -end-20 w-80 h-80 rounded-full bg-cyan-300/25 dark:bg-cyan-500/20 blur-3xl spatial-orb-2" />
        <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-indigo-600 to-cyan-500 p-1.5 border border-white/60 dark:border-white/25 shadow-xl flex items-center justify-center overflow-hidden relative z-10">
          <img src="/ems-logo.png" alt="EMS — Education Management System" className="w-full h-full object-contain rounded-xl" />
        </div>
        <p className="text-sm font-medium text-slate-600 dark:text-slate-300 relative z-10">Loading EMS — Education Management System v7.0...</p>
      </div>
    );
  }

  const isFirstRun = !settings.adminPinHash;

  async function syncAdminUserAccount(hash: string, salt: string) {
    const existingAdmin = db?.users.find((u) => u.id === 1);
    await saveUserAccountDb({
      id: 1,
      username: existingAdmin?.username || 'admin',
      displayName: existingAdmin?.displayName || 'Administrator',
      role: existingAdmin?.role || 'ADMIN',
      passwordHash: hash,
      passwordSalt: salt,
      isActive: existingAdmin?.isActive ?? true,
      createdAt: existingAdmin?.createdAt ?? Date.now(),
    });
  }

  async function handleSetupPin(
    pin: string,
    confirmPin: string,
    recoveryQuestion: string,
    recoveryAnswer: string
  ) {
    setAuthError(null);
    setAuthSuccessNotice(null);
    const pwdErr = validatePasswordInput(pin, confirmPin);
    if (pwdErr) {
      setAuthError(pwdErr);
      return;
    }
    const recErr = validateRecoveryQuestionInput(recoveryQuestion, recoveryAnswer);
    if (recErr) {
      setAuthError(recErr);
      return;
    }
    const salt = generateSalt();
    const hash = await hashSecret(pin, salt);
    const questionCreds = await createRecoveryQuestionCredentials(recoveryQuestion, recoveryAnswer);
    const keyCreds = await createRecoveryKeyCredentials();

    await saveSettingsDb({
      ...settings,
      adminPinHash: hash,
      adminPinSalt: salt,
      ...questionCreds,
      recoveryKeyHash: keyCreds.recoveryKeyHash,
      recoveryKeySalt: keyCreds.recoveryKeySalt,
      recoveryUpdatedAt: Date.now(),
    });
    await syncAdminUserAccount(hash, salt);
    await refreshDb();
    setSetupRecoveryKeyReveal(keyCreds.plainCode);
  }

  function handleCompleteSetup() {
    setSetupRecoveryKeyReveal(null);
    lastActivityRef.current = Date.now();
    setUnlocked(true);
  }

  async function handleLogin(pin: string) {
    setAuthError(null);
    setAuthSuccessNotice(null);
    const valid = await verifySecret(pin, settings.adminPinSalt, settings.adminPinHash);
    if (!valid) {
      setAuthError('Incorrect administrator PIN or password.');
      return;
    }
    recoveryVerificationRef.current = null;
    recoveryRateLimitRef.current = createInitialRateLimitState();
    lastActivityRef.current = Date.now();
    setUnlocked(true);
  }

  async function handleVerifyRecovery(method: RecoveryMethod, secret: string): Promise<string | null> {
    setAuthError(null);
    const remainingSec = getRateLimitRemainingSeconds(recoveryRateLimitRef.current);
    if (remainingSec > 0) {
      return `Too many failed recovery attempts. Please wait ${remainingSec} seconds before trying again.`;
    }
    if (!secret.trim()) {
      return method === 'question'
        ? 'Please enter your recovery answer.'
        : 'Please enter your backup recovery key.';
    }
    const valid = await verifyRecoveryProof(settings, method, secret);
    if (!valid) {
      const nextRate = recordRecoveryFailure(recoveryRateLimitRef.current);
      recoveryRateLimitRef.current = nextRate;
      const lockSec = getRateLimitRemainingSeconds(nextRate);
      if (lockSec > 0) {
        return `Incorrect verification details. Recovery temporarily locked for ${lockSec} seconds.`;
      }
      const attemptsLeft = 5 - nextRate.failedAttempts;
      return `Verification failed. ${attemptsLeft} attempt${attemptsLeft === 1 ? '' : 's'} remaining before cooldown.`;
    }
    recoveryRateLimitRef.current = createInitialRateLimitState();
    recoveryVerificationRef.current = { method, verifiedAt: Date.now() };
    return null;
  }

  async function handleResetPasswordWithRecovery(newPin: string, confirmNewPin: string): Promise<string | null> {
    const verified = recoveryVerificationRef.current;
    if (!verified || Date.now() - verified.verifiedAt > 10 * 60_000) {
      recoveryVerificationRef.current = null;
      return 'Identity verification expired. Please restart recovery verification.';
    }
    const pwdErr = validatePasswordInput(newPin, confirmNewPin);
    if (pwdErr) {
      return pwdErr;
    }

    const salt = generateSalt();
    const hash = await hashSecret(newPin, salt);
    const usedKeyMethod = verified.method === 'key';
    await saveSettingsDb({
      ...settings,
      adminPinHash: hash,
      adminPinSalt: salt,
      ...(usedKeyMethod ? { recoveryKeyHash: '', recoveryKeySalt: '' } : {}),
      recoveryUpdatedAt: Date.now(),
    });
    await syncAdminUserAccount(hash, salt);
    await refreshDb();

    recoveryVerificationRef.current = null;
    setUnlocked(false);
    setAuthError(null);
    setAuthSuccessNotice(
      usedKeyMethod
        ? 'Password reset successfully. Your one-time recovery key was deactivated; sign in with your new password and generate a fresh key in Settings.'
        : 'Password reset successfully. Sign in with your new PIN or password.'
    );
    return null;
  }

  function handleCancelRecovery() {
    recoveryVerificationRef.current = null;
    setAuthError(null);
  }

  if (!unlocked) {
    return (
      <AuthGate
        mode={setupRecoveryKeyReveal ? 'recovery-reveal' : isFirstRun ? 'setup' : 'login'}
        academyName={activeAcademy.name}
        logoDataUrl={activeAcademy.logoDataUrl}
        t={t}
        error={authError}
        successNotice={authSuccessNotice}
        setupRecoveryKey={setupRecoveryKeyReveal}
        recoveryQuestion={settings.recoveryQuestion}
        hasRecoveryQuestion={hasConfiguredRecoveryQuestion(settings)}
        hasRecoveryKey={hasConfiguredRecoveryKey(settings)}
        isDarkMode={settings.isDarkMode}
        onToggleTheme={() => {
          saveSettingsDb({ ...settings, isDarkMode: !settings.isDarkMode }).then(refreshDb);
        }}
        onSetupPin={handleSetupPin}
        onCompleteSetup={handleCompleteSetup}
        onLogin={handleLogin}
        onVerifyRecovery={handleVerifyRecovery}
        onResetPasswordWithRecovery={handleResetPasswordWithRecovery}
        onCancelRecovery={handleCancelRecovery}
      />
    );
  }

  async function handleSaveSettings(next: AcademySettings) {
    await saveSettingsDb(next);
    await refreshDb();
  }

  async function handleSwitchAcademy(academyId: number) {
    setSelectedStudentId(null);
    await saveSettingsDb({ ...settings, activeAcademyId: academyId });
    await refreshDb();
  }

  async function handleSaveAcademyProfile(profile: AcademyProfile) {
    await saveAcademyProfileDb(profile);
    await refreshDb();
  }

  async function handleCreateAcademyProfile(name: string) {
    const nextId = db!.academyProfiles.reduce((m, a) => Math.max(m, a.id), 0) + 1;
    const created: AcademyProfile = {
      ...createDefaultAcademyProfile(),
      id: nextId,
      name,
      createdAt: Date.now(),
    };
    await saveAcademyProfileDb(created);
    const maxTplId = db!.classSubjects.reduce((m, t) => Math.max(m, t.id), 0) + 1;
    await saveClassSubjectsBatchDb(buildAllPunjabTemplates(nextId, maxTplId));
    await saveSettingsDb({ ...settings, activeAcademyId: nextId });
    setSelectedStudentId(null);
    await refreshDb();
  }

  async function handleDeleteAcademyProfile(academyId: number) {
    if (db!.academyProfiles.length <= 1) return;
    await deleteAcademyProfileDb(academyId);
    if (settings.activeAcademyId === academyId) {
      const remaining = db!.academyProfiles.find((p) => p.id !== academyId);
      if (remaining) {
        await saveSettingsDb({ ...settings, activeAcademyId: remaining.id });
      }
    }
    setSelectedStudentId(null);
    await refreshDb();
  }

  async function handleChangePin(currentPin: string, newPin: string, confirmPin: string): Promise<string | null> {
    const ok = await verifySecret(currentPin, settings.adminPinSalt, settings.adminPinHash);
    if (!ok) return 'Current PIN is incorrect.';
    const pwdErr = validatePasswordInput(newPin, confirmPin);
    if (pwdErr) return pwdErr;
    const salt = generateSalt();
    const hash = await hashSecret(newPin, salt);
    await saveSettingsDb({ ...settings, adminPinHash: hash, adminPinSalt: salt });
    await syncAdminUserAccount(hash, salt);
    await refreshDb();
    return null;
  }

  async function handleUpdateRecoveryQuestion(
    currentPin: string,
    question: string,
    answer: string
  ): Promise<string | null> {
    const ok = await verifySecret(currentPin, settings.adminPinSalt, settings.adminPinHash);
    if (!ok) return 'Current PIN is incorrect.';
    const recErr = validateRecoveryQuestionInput(question, answer);
    if (recErr) return recErr;
    const creds = await createRecoveryQuestionCredentials(question, answer);
    await saveSettingsDb({
      ...settings,
      ...creds,
      recoveryUpdatedAt: Date.now(),
    });
    await refreshDb();
    return null;
  }

  async function handleRegenerateRecoveryKey(
    currentPin: string
  ): Promise<{ error?: string; recoveryKey?: string }> {
    const ok = await verifySecret(currentPin, settings.adminPinSalt, settings.adminPinHash);
    if (!ok) return { error: 'Current PIN is incorrect.' };
    const creds = await createRecoveryKeyCredentials();
    await saveSettingsDb({
      ...settings,
      recoveryKeyHash: creds.recoveryKeyHash,
      recoveryKeySalt: creds.recoveryKeySalt,
      recoveryUpdatedAt: Date.now(),
    });
    await refreshDb();
    return { recoveryKey: creds.plainCode };
  }

  async function handleSaveStudent(
    data: Omit<Student, 'id' | 'studentCode' | 'createdAt'>,
    existingId?: number
  ): Promise<string | null> {
    const duplicate = scoped.students.find(
      (s) => s.className === data.className && s.rollNumber === data.rollNumber && s.id !== existingId
    );
    if (duplicate) {
      return `Roll number ${data.rollNumber} already exists in ${data.className}.`;
    }
    const existing = existingId ? db!.students.find((s) => s.id === existingId) : undefined;
    let nextId = existing?.id ?? (db!.students.reduce((m, s) => Math.max(m, s.id), 0) + 1);
    const year = data.admissionDate.slice(0, 4) || '2026';
    let candidateCode = `EMS-${year}-${String(nextId).padStart(3, '0')}`;
    while (!existing && db!.students.some((s) => s.studentCode === candidateCode)) {
      nextId++;
      candidateCode = `EMS-${year}-${String(nextId).padStart(3, '0')}`;
    }
    const studentCode = existing?.studentCode ?? candidateCode;
    await saveStudentDb({
      ...data,
      academyId: existing?.academyId ?? activeAcademy.id,
      id: nextId,
      studentCode,
      createdAt: existing?.createdAt ?? Date.now(),
    });
    await refreshDb();
    return null;
  }

  async function handleDeleteStudent(id: number) {
    await deleteStudentCascadeDb(id);
    if (selectedStudentId === id) setSelectedStudentId(null);
    await refreshDb();
  }

  async function handleMarkAttendance(studentId: number, date: string, status: AttendanceStatus) {
    const existing = db!.attendance.find((a) => a.studentId === studentId && a.date === date);
    const id = existing?.id ?? (db!.attendance.reduce((m, a) => Math.max(m, a.id), 0) + 1);
    await upsertAttendanceDb({ id, studentId, date, status, remarks: '' });
    await refreshDb();
  }

  async function handleBulkMark(className: string, date: string, status: AttendanceStatus) {
    let nextId = db!.attendance.reduce((m, a) => Math.max(m, a.id), 0) + 1;
    const targets = scoped.students.filter((s) => s.isActive && (className === 'ALL' || s.className === className));
    for (const st of targets) {
      const existing = db!.attendance.find((a) => a.studentId === st.id && a.date === date);
      const id = existing?.id ?? nextId++;
      await upsertAttendanceDb({ id, studentId: st.id, date, status, remarks: '' });
    }
    await refreshDb();
  }

  async function handleRecordPayment(
    student: Student,
    month: string,
    amount: number,
    paymentDate: string,
    notes: string
  ): Promise<FeePayment> {
    const existing = db!.fees.find((f) => f.studentId === student.id && f.feeMonth === month);
    const totalFee = student.monthlyFee;
    const cumulative = Math.min(totalFee, (existing?.amountPaid ?? 0) + amount);
    const remainingBalance = Math.max(0, totalFee - cumulative);
    const id = existing?.id ?? (db!.fees.reduce((m, f) => Math.max(m, f.id), 0) + 1);
    const receiptNumber =
      existing?.receiptNumber ?? `EMS-${month.replace('-', '')}-${String(1000 + id)}`;
    const record: FeePayment = {
      id,
      studentId: student.id,
      feeMonth: month,
      totalFee,
      amountPaid: cumulative,
      remainingBalance,
      paymentDate,
      receiptNumber,
      notes,
    };
    await upsertFeePaymentDb(record);
    await refreshDb();
    return record;
  }

  async function handleCreateExam(
    title: string,
    examType: ExamType,
    examDate: string,
    className: string,
    section: string,
    studyGroup: string,
    isUpcoming: boolean,
    subjectsList: { subjectName: string; totalMarks: number }[]
  ) {
    const examId = db!.exams.reduce((m, e) => Math.max(m, e.id), 0) + 1;
    await saveExamDb({
      id: examId,
      academyId: activeAcademy.id,
      title,
      examType,
      examDate,
      className,
      section,
      studyGroup,
      isUpcoming,
      createdAt: Date.now(),
    });
    let subId = db!.subjects.reduce((m, s) => Math.max(m, s.id), 0) + 1;
    for (const sub of subjectsList) {
      await saveExamSubjectDb({ id: subId++, examId, subjectName: sub.subjectName, totalMarks: sub.totalMarks });
    }
    await refreshDb();
  }

  async function handleDeleteExam(examId: number) {
    await deleteExamCascadeDb(examId);
    await refreshDb();
  }

  async function handleSaveMark(examId: number, subjectId: number, studentId: number, obtainedMarks: number) {
    const existing = db!.marks.find(
      (m) => m.examId === examId && m.subjectId === subjectId && m.studentId === studentId
    );
    const id = existing?.id ?? (db!.marks.reduce((m, x) => Math.max(m, x.id), 0) + 1);
    await upsertExamMarkDb({ id, examId, subjectId, studentId, obtainedMarks });
    await refreshDb();
  }

  async function handleSaveExamRemark(examId: number, studentId: number, remarks: string) {
    const existing = db!.examRemarks.find((r) => r.examId === examId && r.studentId === studentId);
    const id = existing?.id ?? (db!.examRemarks.reduce((m, x) => Math.max(m, x.id), 0) + 1);
    await upsertExamRemarkDb({ id, examId, studentId, remarks });
    await refreshDb();
  }

  async function handleSaveStudyPlan(plan: Omit<StudyPlan, 'id' | 'createdAt'>, existingId?: number) {
    const existing = existingId ? db!.studyPlans.find((p) => p.id === existingId) : undefined;
    const id = existing?.id ?? (db!.studyPlans.reduce((m, p) => Math.max(m, p.id), 0) + 1);
    await saveStudyPlanDb({
      ...plan,
      academyId: existing?.academyId ?? activeAcademy.id,
      id,
      createdAt: existing?.createdAt ?? Date.now(),
    });
    await refreshDb();
  }

  async function handleToggleStudyPlan(plan: StudyPlan) {
    await saveStudyPlanDb({ ...plan, isCompleted: !plan.isCompleted });
    await refreshDb();
  }

  async function handleDeleteStudyPlan(id: number) {
    await deleteStudyPlanDb(id);
    await refreshDb();
  }

  async function handleSaveClassSubject(item: Omit<ClassSubjectTemplate, 'id'>, existingId?: number) {
    const id = existingId ?? (db!.classSubjects.reduce((m, tEntry) => Math.max(m, tEntry.id), 0) + 1);
    await saveClassSubjectDb({ ...item, academyId: activeAcademy.id, id });
    await refreshDb();
  }

  async function handleDeleteClassSubject(id: number) {
    await deleteClassSubjectDb(id);
    await refreshDb();
  }

  async function handleResetPunjabDefaults(className: string, studyGroup: string) {
    const existingMatches = scoped.classSubjects.filter(
      (tEntry) => tEntry.className === className && tEntry.studyGroup.toLowerCase() === studyGroup.toLowerCase()
    );
    for (const old of existingMatches) {
      await deleteClassSubjectDb(old.id);
    }
    let nextId = db!.classSubjects.reduce((m, tEntry) => Math.max(m, tEntry.id), 0) + 1;
    const defaults = defaultSubjectsFor(className, studyGroup).map((seed) => ({
      id: nextId++,
      academyId: activeAcademy.id,
      className,
      studyGroup,
      subjectName: seed.subjectName,
      maxMarks: seed.maxMarks,
      isCompulsory: seed.isCompulsory,
    }));
    await saveClassSubjectsBatchDb(defaults);
    await refreshDb();
  }

  async function handleSaveTimetable(entry: Omit<TimetableEntry, 'id'>, existingId?: number) {
    const id = existingId ?? (db!.timetable.reduce((m, tEntry) => Math.max(m, tEntry.id), 0) + 1);
    await saveTimetableEntryDb({ ...entry, academyId: activeAcademy.id, id });
    await refreshDb();
  }

  async function handleDeleteTimetable(id: number) {
    await deleteTimetableEntryDb(id);
    await refreshDb();
  }

  async function handleSaveNotice(notice: Omit<Notice, 'id' | 'createdAt'>, existingId?: number) {
    const existing = existingId ? db!.notices.find((n) => n.id === existingId) : undefined;
    const id = existing?.id ?? (db!.notices.reduce((m, n) => Math.max(m, n.id), 0) + 1);
    await saveNoticeDb({
      ...notice,
      academyId: existing?.academyId ?? activeAcademy.id,
      id,
      createdAt: existing?.createdAt ?? Date.now(),
    });
    await refreshDb();
  }

  async function handleDeleteNotice(id: number) {
    await deleteNoticeDb(id);
    await refreshDb();
  }

  async function handleExportBackup() {
    const snapshot = await exportSnapshotDb();
    const blob = new Blob([JSON.stringify(snapshot, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `ems_v7_backup_${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
    await refreshDb();
  }

  async function handleRestoreBackup(snapshot: AcademySnapshot) {
    await restoreSnapshotDb(snapshot, settings);
    setSelectedStudentId(null);
    await refreshDb();
  }

  async function handleAddStaffMember(
    displayName: string,
    username: string,
    role: UserRole,
    passcode: string
  ): Promise<string | null> {
    const cleanName = displayName.trim();
    const cleanUser = username.trim().toLowerCase();
    if (!cleanName || !cleanUser) {
      return 'Full name and username/code are required.';
    }
    if (db!.users.some((u) => u.username.toLowerCase() === cleanUser)) {
      return `Username "@${cleanUser}" already exists.`;
    }
    const effectivePass = passcode.trim() || '1234';
    if (effectivePass.length < 4) {
      return 'Passcode must be at least 4 characters.';
    }
    const salt = generateSalt();
    const hash = await hashSecret(effectivePass, salt);
    const nextId = Math.max(1, db!.users.reduce((m, u) => Math.max(m, u.id), 1)) + 1;
    await saveUserAccountDb({
      id: nextId,
      username: cleanUser,
      displayName: cleanName,
      role,
      passwordHash: hash,
      passwordSalt: salt,
      isActive: true,
      createdAt: Date.now(),
    });
    await refreshDb();
    return null;
  }

  async function handleDeleteStaffMember(id: number) {
    await deleteUserAccountDb(id);
    await refreshDb();
  }

  async function handleSaveStaffBiodata(
    data: Omit<StaffMember, 'id' | 'createdAt'>,
    existingId?: number
  ): Promise<string | null> {
    const existing = existingId ? db!.staffMembers.find((s) => s.id === existingId) : undefined;
    const id = existing?.id ?? (db!.staffMembers.reduce((m, s) => Math.max(m, s.id), 0) + 1);
    await saveStaffMemberDb({
      ...data,
      academyId: existing?.academyId ?? activeAcademy.id,
      id,
      createdAt: existing?.createdAt ?? Date.now(),
    });
    await refreshDb();
    return null;
  }

  async function handleDeleteStaffBiodata(id: number) {
    await deleteStaffCascadeDb(id);
    await refreshDb();
  }

  async function handleMarkStaffAttendance(
    staffId: number,
    date: string,
    status: AttendanceStatus,
    remarks: string
  ) {
    const existing = db!.staffAttendance.find((a) => a.staffId === staffId && a.date === date);
    const id = existing?.id ?? (db!.staffAttendance.reduce((m, a) => Math.max(m, a.id), 0) + 1);
    await upsertStaffAttendanceDb({ id, staffId, date, status, remarks });
    await refreshDb();
  }

  const selectedStudent = selectedStudentId ? scoped.students.find((s) => s.id === selectedStudentId) ?? null : null;
  const activeNavItem = navItems.find((n) => n.key === activeNav)!;
  const logoSrc = activeAcademy.logoDataUrl || '/ems-logo.png';

  const mobileDockItems: Array<{ key: NavKey; label: string; icon: typeof LayoutDashboard }> = [
    { key: 'dashboard', label: t.nav.dashboard.split(' ')[0], icon: LayoutDashboard },
    { key: 'students', label: t.nav.students.split(' ')[0], icon: Users },
    { key: 'results', label: t.nav.results.split(' ')[0], icon: BarChart3 },
    { key: 'staff', label: t.nav.staff.split(' ')[0], icon: Briefcase },
    { key: 'fees', label: t.nav.fees.split(' ')[0], icon: Wallet },
  ];

  return (
    <div className="min-h-screen flex bg-[#f4f7fc] dark:bg-[#040711] text-slate-900 dark:text-slate-100 relative overflow-x-hidden">
      {/* Layered Spatial Ambient Orbs */}
      <div className="pointer-events-none fixed -top-32 -start-28 w-[26rem] h-[26rem] rounded-full bg-indigo-400/22 dark:bg-indigo-600/26 blur-[90px] spatial-orb-1" />
      <div className="pointer-events-none fixed top-[30%] -end-28 w-[24rem] h-[24rem] rounded-full bg-cyan-300/22 dark:bg-cyan-500/18 blur-[90px] spatial-orb-2" />
      <div className="pointer-events-none fixed -bottom-28 start-[22%] w-[24rem] h-[24rem] rounded-full bg-purple-300/20 dark:bg-purple-600/22 blur-[95px] spatial-orb-3" />

      {/* Desktop Spatial Glass Sidebar */}
      <aside className="hidden lg:flex lg:w-[264px] lg:flex-col sticky top-0 h-screen border-e border-slate-900/[0.07] dark:border-white/[0.10] liquid-glass-strong shrink-0 z-20">
        <div className="h-16 px-4 flex items-center gap-3 border-b border-slate-900/[0.06] dark:border-white/[0.08] shrink-0">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-600 to-cyan-500 p-1 border border-white/50 shadow-md flex items-center justify-center overflow-hidden shrink-0">
            <img
              src={logoSrc}
              alt={activeAcademy.name}
              referrerPolicy="no-referrer"
              className="w-full h-full object-contain rounded-lg"
            />
          </div>
          <div className="min-w-0 flex-1">
            <div className="text-[14px] font-bold tracking-tight truncate text-slate-900 dark:text-white leading-tight">
              {activeAcademy.name}
            </div>
            <div className="text-[11px] font-medium text-indigo-600 dark:text-cyan-300 truncate mt-0.5">
              {t.versionLabel}
            </div>
          </div>
        </div>

        <nav className="flex-1 p-3 space-y-1 overflow-y-auto">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeNav === item.key && !selectedStudent;
            return (
              <button
                key={item.key}
                onClick={() => {
                  setSelectedStudentId(null);
                  setActiveNav(item.key);
                }}
                className={`w-full min-h-[42px] flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-[13.5px] font-medium transition-all cursor-pointer whitespace-nowrap active:scale-[0.98] ${
                  active
                    ? 'liquid-pill-active font-semibold'
                    : 'text-slate-700 dark:text-slate-300 hover:bg-slate-900/[0.04] dark:hover:bg-white/[0.06] hover:text-slate-950 dark:hover:text-white'
                }`}
              >
                <Icon className="w-[18px] h-[18px] shrink-0" />
                <span className="truncate">{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="p-3 border-t border-slate-900/[0.06] dark:border-white/[0.08] shrink-0">
          <button
            onClick={() => setUnlocked(false)}
            className="w-full min-h-[42px] flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-[13.5px] font-medium text-red-600 dark:text-red-400 hover:bg-red-500/10 transition-colors cursor-pointer whitespace-nowrap active:scale-[0.98]"
          >
            <LogOut className="w-[18px] h-[18px] shrink-0" />
            <span>{t.auth.logout}</span>
          </button>
        </div>
      </aside>

      <div className="flex-1 flex flex-col min-w-0 relative z-10">
        <header className="sticky top-0 z-30 h-16 px-4 lg:px-6 border-b border-slate-900/[0.07] dark:border-white/[0.10] liquid-glass-strong flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 min-w-0">
            <button
              onClick={() => setMobileMenuOpen(true)}
              className="lg:hidden h-10 w-10 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer shrink-0"
              aria-label="Open Menu"
            >
              <Menu className="w-[18px] h-[18px]" />
            </button>
            <div className="min-w-0">
              <h1 className="text-[16px] sm:text-[17px] font-bold tracking-tight truncate text-slate-900 dark:text-white leading-tight">
                {selectedStudent ? selectedStudent.fullName : activeNavItem.label}
              </h1>
              <p className="text-[11px] font-medium text-slate-500 dark:text-slate-400 truncate lg:hidden">
                {activeAcademy.name}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            {db.academyProfiles.length > 1 && (
              <select
                value={activeAcademy.id}
                onChange={(e) => handleSwitchAcademy(Number(e.target.value))}
                className="hidden sm:block h-10 px-3 rounded-xl liquid-input text-xs font-semibold max-w-[175px] cursor-pointer"
                title="Switch Active Academy"
              >
                {db.academyProfiles.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.name}
                  </option>
                ))}
              </select>
            )}
            <button
              onClick={() =>
                handleSaveSettings({ ...settings, language: settings.language === 'ur' ? 'en' : 'ur' })
              }
              className="h-10 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap"
              title="Toggle Urdu / English"
            >
              <Languages className="w-4 h-4 shrink-0" />
              <span>{settings.language === 'ur' ? 'English' : 'اردو'}</span>
            </button>
            <button
              onClick={() => handleSaveSettings({ ...settings, isDarkMode: !settings.isDarkMode })}
              className="h-10 w-10 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer shrink-0"
              aria-label="Toggle Theme"
              title={settings.isDarkMode ? 'Switch to Light Mode' : 'Switch to Dark Mode'}
            >
              {settings.isDarkMode ? (
                <Sun className="w-[18px] h-[18px] text-amber-400" />
              ) : (
                <Moon className="w-[18px] h-[18px] text-indigo-600" />
              )}
            </button>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-5 lg:p-6 pb-28 lg:pb-8 max-w-7xl w-full mx-auto">
          {selectedStudent ? (
            <StudentProfileView
              student={selectedStudent}
              settings={effectiveSettings}
              activeAcademy={activeAcademy}
              attendance={scoped.attendance}
              fees={scoped.fees}
              exams={scoped.exams}
              subjects={scoped.subjects}
              marks={scoped.marks}
              onBack={() => setSelectedStudentId(null)}
            />
          ) : (
            <>
              {activeNav === 'dashboard' && (
                <DashboardView
                  settings={effectiveSettings}
                  activeAcademy={activeAcademy}
                  students={scoped.students}
                  attendance={scoped.attendance}
                  fees={scoped.fees}
                  exams={scoped.exams}
                  subjects={scoped.subjects}
                  marks={scoped.marks}
                  notices={scoped.notices}
                  studyPlans={scoped.studyPlans}
                  t={t}
                  onNavigate={(tab) => setActiveNav(tab)}
                  onOpenStudent={(id) => {
                    setActiveNav('students');
                    setSelectedStudentId(id);
                  }}
                />
              )}
              {activeNav === 'students' && (
                <StudentsView
                  academyId={activeAcademy.id}
                  students={scoped.students}
                  defaultFee={activeAcademy.defaultMonthlyFee}
                  currency={activeAcademy.currency}
                  t={t}
                  onSaveStudent={handleSaveStudent}
                  onDeleteStudent={handleDeleteStudent}
                  onOpenProfile={(id) => setSelectedStudentId(id)}
                />
              )}
              {activeNav === 'attendance' && (
                <AttendanceView
                  students={scoped.students}
                  attendance={scoped.attendance}
                  t={t}
                  onMarkAttendance={handleMarkAttendance}
                  onBulkMark={handleBulkMark}
                />
              )}
              {activeNav === 'fees' && (
                <FeesView
                  settings={effectiveSettings}
                  students={scoped.students}
                  fees={scoped.fees}
                  t={t}
                  onRecordPayment={handleRecordPayment}
                />
              )}
              {activeNav === 'results' && (
                <ExamsResultsView
                  settings={effectiveSettings}
                  activeAcademy={activeAcademy}
                  students={scoped.students}
                  exams={scoped.exams}
                  subjects={scoped.subjects}
                  marks={scoped.marks}
                  examRemarks={scoped.examRemarks}
                  classSubjects={scoped.classSubjects}
                  onCreateExam={handleCreateExam}
                  onDeleteExam={handleDeleteExam}
                  onSaveMark={handleSaveMark}
                  onSaveRemark={handleSaveExamRemark}
                />
              )}
              {activeNav === 'studyPlanner' && (
                <StudyPlannerView
                  academyId={activeAcademy.id}
                  studyPlans={scoped.studyPlans}
                  students={scoped.students}
                  onSavePlan={handleSaveStudyPlan}
                  onToggleComplete={handleToggleStudyPlan}
                  onDeletePlan={handleDeleteStudyPlan}
                />
              )}
              {activeNav === 'classSubjects' && (
                <ClassSubjectsView
                  academyId={activeAcademy.id}
                  templates={scoped.classSubjects}
                  onSaveSubject={handleSaveClassSubject}
                  onDeleteSubject={handleDeleteClassSubject}
                  onResetPunjabDefaults={handleResetPunjabDefaults}
                />
              )}
              {activeNav === 'timetable' && (
                <TimetableView
                  timetable={scoped.timetable}
                  students={scoped.students}
                  onSave={handleSaveTimetable}
                  onDelete={handleDeleteTimetable}
                />
              )}
              {activeNav === 'notices' && (
                <NoticesView
                  notices={scoped.notices}
                  onSave={handleSaveNotice}
                  onDelete={handleDeleteNotice}
                />
              )}
              {activeNav === 'staff' && (
                <StaffScreen
                  academyId={activeAcademy.id}
                  currency={activeAcademy.currency}
                  isDarkMode={settings.isDarkMode}
                  staffMembers={scoped.staffMembers}
                  staffAttendance={scoped.staffAttendance}
                  onSaveStaff={handleSaveStaffBiodata}
                  onDeleteStaff={handleDeleteStaffBiodata}
                  onMarkStaffAttendance={handleMarkStaffAttendance}
                />
              )}
              {activeNav === 'reports' && (
                <ReportsView
                  settings={effectiveSettings}
                  students={scoped.students}
                  attendance={scoped.attendance}
                  fees={scoped.fees}
                  exams={scoped.exams}
                  subjects={scoped.subjects}
                  marks={scoped.marks}
                  timetable={scoped.timetable}
                />
              )}
              {activeNav === 'settings' && (
                <SettingsView
                  settings={settings}
                  academyProfiles={db.academyProfiles}
                  activeAcademy={activeAcademy}
                  staffMembers={db.users.filter((u) => u.id !== 1)}
                  t={t}
                  onSaveSettings={handleSaveSettings}
                  onSwitchAcademy={handleSwitchAcademy}
                  onSaveAcademyProfile={handleSaveAcademyProfile}
                  onCreateAcademyProfile={handleCreateAcademyProfile}
                  onDeleteAcademyProfile={handleDeleteAcademyProfile}
                  onAddStaffMember={handleAddStaffMember}
                  onDeleteStaffMember={handleDeleteStaffMember}
                  onChangePin={handleChangePin}
                  onUpdateRecoveryQuestion={handleUpdateRecoveryQuestion}
                  onRegenerateRecoveryKey={handleRegenerateRecoveryKey}
                  onExportBackup={handleExportBackup}
                  onRestoreBackup={handleRestoreBackup}
                  onOpenAboutEms={() => setActiveNav('aboutEms')}
                  onLogout={() => {
                    setAuthSuccessNotice(null);
                    setUnlocked(false);
                  }}
                />
              )}
              {activeNav === 'aboutEms' && <AboutEmsView />}
              {activeNav === 'android' && <AndroidProjectHub />}
            </>
          )}
        </main>
      </div>

      {/* Floating Spatial Liquid Glass Bottom Navigation Bar (Mobile) */}
      <nav
        aria-label="Primary Mobile Navigation"
        className="lg:hidden fixed bottom-3 inset-x-3 z-30 mx-auto max-w-md liquid-glass-strong rounded-3xl p-1.5 grid grid-cols-5 gap-1"
      >
        {mobileDockItems.map((item) => {
          const Icon = item.icon;
          const active = activeNav === item.key && !selectedStudent;
          return (
            <button
              key={item.key}
              onClick={() => {
                setSelectedStudentId(null);
                setActiveNav(item.key);
              }}
              className={`min-h-[52px] flex flex-col items-center justify-center gap-1 rounded-2xl px-1 py-1.5 transition-all cursor-pointer active:scale-[0.95] ${
                active
                  ? 'liquid-pill-active font-bold'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
              }`}
            >
              <Icon className="w-[18px] h-[18px] shrink-0" />
              <span className="text-[11px] leading-none tracking-tight whitespace-nowrap truncate max-w-full">
                {item.label}
              </span>
            </button>
          );
        })}
      </nav>

      {/* Slide-Over Mobile Drawer (All 14 Modules) */}
      {mobileMenuOpen && (
        <div className="fixed inset-0 z-50 lg:hidden bg-black/55 backdrop-blur-sm flex">
          <div className="w-[290px] max-w-[85vw] liquid-glass-strong h-full p-4 flex flex-col border-e border-slate-900/[0.08] dark:border-white/[0.12]">
            <div className="flex items-center justify-between gap-2 pb-4 border-b border-slate-900/[0.06] dark:border-white/[0.08]">
              <div className="flex items-center gap-2.5 min-w-0">
                <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-600 to-cyan-500 p-1 border border-white/50 flex items-center justify-center overflow-hidden shrink-0">
                  <img src={logoSrc} alt={activeAcademy.name} className="w-full h-full object-contain rounded-lg" />
                </div>
                <div className="min-w-0">
                  <span className="block text-sm font-bold truncate text-slate-900 dark:text-white">{activeAcademy.name}</span>
                  <span className="block text-[11px] font-medium text-indigo-600 dark:text-cyan-300">{t.versionLabel}</span>
                </div>
              </div>
              <button
                onClick={() => setMobileMenuOpen(false)}
                className="h-10 w-10 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer shrink-0"
                aria-label="Close Menu"
              >
                <X className="w-[18px] h-[18px]" />
              </button>
            </div>
            <nav className="flex-1 py-3 space-y-1 overflow-y-auto">
              {navItems.map((item) => {
                const Icon = item.icon;
                const active = activeNav === item.key && !selectedStudent;
                return (
                  <button
                    key={item.key}
                    onClick={() => {
                      setSelectedStudentId(null);
                      setActiveNav(item.key);
                      setMobileMenuOpen(false);
                    }}
                    className={`w-full min-h-[44px] flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-[13.5px] font-medium transition-all cursor-pointer whitespace-nowrap active:scale-[0.98] ${
                      active
                        ? 'liquid-pill-active font-semibold'
                        : 'text-slate-700 dark:text-slate-300 hover:bg-slate-900/[0.04] dark:hover:bg-white/[0.06]'
                    }`}
                  >
                    <Icon className="w-[18px] h-[18px] shrink-0" />
                    <span className="truncate">{item.label}</span>
                  </button>
                );
              })}
            </nav>
            <div className="pt-3 border-t border-slate-900/[0.06] dark:border-white/[0.08]">
              <button
                onClick={() => {
                  setMobileMenuOpen(false);
                  setUnlocked(false);
                }}
                className="w-full min-h-[44px] flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-[13.5px] font-medium text-red-600 dark:text-red-400 hover:bg-red-500/10 transition-colors cursor-pointer whitespace-nowrap"
              >
                <LogOut className="w-[18px] h-[18px] shrink-0" />
                <span>{t.auth.logout}</span>
              </button>
            </div>
          </div>
          <div className="flex-1" onClick={() => setMobileMenuOpen(false)} />
        </div>
      )}
    </div>
  );
}
