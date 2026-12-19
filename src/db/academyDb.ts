import {
  AcademyProfile,
  AcademySettings,
  AcademySnapshot,
  AttendanceRecord,
  ClassSubjectTemplate,
  Exam,
  ExamMark,
  ExamRemark,
  ExamSubject,
  FeePayment,
  Notice,
  StaffAttendanceRecord,
  StaffMember,
  Student,
  StudyPlan,
  TimetableEntry,
  UserAccount,
} from '../types/academy';
import { buildAllPunjabTemplates } from '../utils/punjabCurriculum';

const DB_NAME = 'ignite_science_academy_db';
const DB_VERSION = 3;

const STORES = [
  'settings',
  'academy_profiles',
  'students',
  'attendance',
  'fee_payments',
  'exams',
  'exam_subjects',
  'exam_marks',
  'exam_remarks',
  'class_subject_templates',
  'study_plans',
  'timetable_entries',
  'notices',
  'user_accounts',
  'staff_members',
  'staff_attendance',
] as const;

export const DEFAULT_SETTINGS: AcademySettings = {
  id: 1,
  activeAcademyId: 1,
  academyName: 'EMS Education System',
  academyContact: '+92 300 0000000',
  academyAddress: 'Main Campus',
  whatsappNumber: '+92 300 0000000',
  pdfHeaderNote: 'Excellence in Education & Administration',
  primaryColor: '#1D4ED8',
  secondaryColor: '#6D28D9',
  passingPercentage: 33,
  gradeAPlusThreshold: 90,
  gradeAThreshold: 80,
  gradeBThreshold: 70,
  gradeCThreshold: 60,
  gradeDThreshold: 50,
  language: 'en',
  isDarkMode: false,
  currency: 'PKR',
  defaultMonthlyFee: 3500,
  sessionTimeoutMinutes: 15,
  lastBackupDate: '',
  adminPinHash: '',
  adminPinSalt: '',
  recoveryQuestion: '',
  recoveryAnswerHash: '',
  recoveryAnswerSalt: '',
  recoveryKeyHash: '',
  recoveryKeySalt: '',
};

export function createDefaultAcademyProfile(settings: Partial<AcademySettings> = {}): AcademyProfile {
  return {
    id: 1,
    name: settings.academyName || 'EMS Education System',
    logoDataUrl: settings.logoDataUrl,
    profileImageDataUrl: settings.profileImageDataUrl,
    address: settings.academyAddress || 'Main Campus',
    contactNumber: settings.academyContact || '+92 300 0000000',
    whatsappNumber: settings.whatsappNumber || settings.academyContact || '+92 300 0000000',
    pdfHeaderNote: settings.pdfHeaderNote || 'Excellence in Education & Administration',
    primaryColor: settings.primaryColor || '#1D4ED8',
    secondaryColor: settings.secondaryColor || '#6D28D9',
    currency: settings.currency || 'PKR',
    defaultMonthlyFee: settings.defaultMonthlyFee ?? 3500,
    passingPercentage: settings.passingPercentage ?? 33,
    gradeAPlusThreshold: settings.gradeAPlusThreshold ?? 90,
    gradeAThreshold: settings.gradeAThreshold ?? 80,
    gradeBThreshold: settings.gradeBThreshold ?? 70,
    gradeCThreshold: settings.gradeCThreshold ?? 60,
    gradeDThreshold: settings.gradeDThreshold ?? 50,
    createdAt: Date.now(),
  };
}

function openDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      STORES.forEach((store) => {
        if (!db.objectStoreNames.contains(store)) {
          db.createObjectStore(store, { keyPath: 'id' });
        }
      });
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

async function getAllFromStore<T>(db: IDBDatabase, store: string): Promise<T[]> {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(store, 'readonly');
    const req = tx.objectStore(store).getAll();
    req.onsuccess = () => resolve(req.result as T[]);
    req.onerror = () => reject(req.error);
  });
}

async function putItem<T>(store: string, item: T): Promise<void> {
  const db = await openDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(store, 'readwrite');
    tx.objectStore(store).put(item);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

async function putItems<T>(store: string, items: T[]): Promise<void> {
  if (!items.length) return;
  const db = await openDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(store, 'readwrite');
    const objStore = tx.objectStore(store);
    items.forEach((item) => objStore.put(item));
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

async function deleteItem(store: string, id: number): Promise<void> {
  const db = await openDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(store, 'readwrite');
    tx.objectStore(store).delete(id);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export interface FullDbState {
  settings: AcademySettings;
  academyProfiles: AcademyProfile[];
  students: Student[];
  attendance: AttendanceRecord[];
  fees: FeePayment[];
  exams: Exam[];
  subjects: ExamSubject[];
  marks: ExamMark[];
  examRemarks: ExamRemark[];
  classSubjects: ClassSubjectTemplate[];
  studyPlans: StudyPlan[];
  timetable: TimetableEntry[];
  notices: Notice[];
  users: UserAccount[];
  staffMembers: StaffMember[];
  staffAttendance: StaffAttendanceRecord[];
}

export async function loadFullDatabase(): Promise<FullDbState> {
  const db = await openDb();
  const [
    settingsArr,
    profilesArr,
    studentsRaw,
    attendance,
    fees,
    examsRaw,
    subjects,
    marks,
    examRemarks,
    classSubjectsRaw,
    studyPlans,
    timetableRaw,
    noticesRaw,
    users,
    staffMembersRaw,
    staffAttendance,
  ] = await Promise.all([
    getAllFromStore<AcademySettings>(db, 'settings'),
    getAllFromStore<AcademyProfile>(db, 'academy_profiles'),
    getAllFromStore<Student>(db, 'students'),
    getAllFromStore<AttendanceRecord>(db, 'attendance'),
    getAllFromStore<FeePayment>(db, 'fee_payments'),
    getAllFromStore<Exam>(db, 'exams'),
    getAllFromStore<ExamSubject>(db, 'exam_subjects'),
    getAllFromStore<ExamMark>(db, 'exam_marks'),
    getAllFromStore<ExamRemark>(db, 'exam_remarks'),
    getAllFromStore<ClassSubjectTemplate>(db, 'class_subject_templates'),
    getAllFromStore<StudyPlan>(db, 'study_plans'),
    getAllFromStore<TimetableEntry>(db, 'timetable_entries'),
    getAllFromStore<Notice>(db, 'notices'),
    getAllFromStore<UserAccount>(db, 'user_accounts'),
    getAllFromStore<StaffMember>(db, 'staff_members'),
    getAllFromStore<StaffAttendanceRecord>(db, 'staff_attendance'),
  ]);

  const isLegacyDefaultName = (v?: string) => !!v && v.trim().toLowerCase() === ['ignite', 'science', 'academy'].join(' ');
  const isLegacyDefaultAddr = (v?: string) => !!v && v.trim().toLowerCase() === 'main science campus, lahore';
  const isLegacyDefaultNote = (v?: string) => !!v && v.trim().toLowerCase() === 'excellence in science & character';

  let settings: AcademySettings = { ...DEFAULT_SETTINGS, ...(settingsArr[0] ?? {}) };
  let settingsChanged = settingsArr.length === 0;
  if (isLegacyDefaultName(settings.academyName)) {
    settings = { ...settings, academyName: 'EMS Education System' };
    settingsChanged = true;
  }
  if (isLegacyDefaultAddr(settings.academyAddress)) {
    settings = { ...settings, academyAddress: 'Main Campus' };
    settingsChanged = true;
  }
  if (isLegacyDefaultNote(settings.pdfHeaderNote)) {
    settings = { ...settings, pdfHeaderNote: 'Excellence in Education & Administration' };
    settingsChanged = true;
  }

  let academyProfiles = profilesArr;
  if (academyProfiles.length === 0) {
    const seeded = createDefaultAcademyProfile(settings);
    academyProfiles = [seeded];
    await putItem('academy_profiles', seeded);
    if (!settings.activeAcademyId) {
      settings = { ...settings, activeAcademyId: seeded.id };
      settingsChanged = true;
    }
  } else {
    const migratedProfiles: AcademyProfile[] = [];
    for (const prof of academyProfiles) {
      if (isLegacyDefaultName(prof.name) || isLegacyDefaultAddr(prof.address) || isLegacyDefaultNote(prof.pdfHeaderNote)) {
        const updatedProf: AcademyProfile = {
          ...prof,
          name: isLegacyDefaultName(prof.name) ? 'EMS Education System' : prof.name,
          address: isLegacyDefaultAddr(prof.address) ? 'Main Campus' : prof.address,
          pdfHeaderNote: isLegacyDefaultNote(prof.pdfHeaderNote) ? 'Excellence in Education & Administration' : prof.pdfHeaderNote,
        };
        await putItem('academy_profiles', updatedProf);
        migratedProfiles.push(updatedProf);
      } else {
        migratedProfiles.push(prof);
      }
    }
    academyProfiles = migratedProfiles;
  }

  const defaultAcademyId = academyProfiles[0].id;
  if (!settings.activeAcademyId || !academyProfiles.some((a) => a.id === settings.activeAcademyId)) {
    settings = { ...settings, activeAcademyId: defaultAcademyId };
    settingsChanged = true;
  }
  if (settingsChanged) {
    await putItem('settings', settings);
  }

  let classSubjects = classSubjectsRaw;
  if (classSubjects.length === 0) {
    classSubjects = buildAllPunjabTemplates(defaultAcademyId, 1);
    await putItems('class_subject_templates', classSubjects);
  }

  // Non-destructive normalization for v2.0 records missing academyId / examType / studyGroup
  const students = studentsRaw.map((s) => ({
    ...s,
    academyId: s.academyId ?? defaultAcademyId,
    section: s.section ?? '',
    studyGroup: s.studyGroup ?? 'Science',
  }));
  const exams = examsRaw.map((ex) => ({
    ...ex,
    academyId: ex.academyId ?? defaultAcademyId,
    examType: ex.examType ?? 'MONTHLY',
    section: ex.section ?? '',
    studyGroup: ex.studyGroup ?? 'Science',
  }));
  const timetable = timetableRaw.map((entry) => ({
    ...entry,
    academyId: entry.academyId ?? defaultAcademyId,
  }));
  const notices = noticesRaw.map((n) => ({
    ...n,
    academyId: n.academyId ?? defaultAcademyId,
  }));
  const staffMembers = staffMembersRaw.map((s) => ({
    ...s,
    academyId: s.academyId ?? defaultAcademyId,
  }));

  return {
    settings,
    academyProfiles,
    students,
    attendance,
    fees,
    exams,
    subjects,
    marks,
    examRemarks,
    classSubjects,
    studyPlans,
    timetable,
    notices,
    users,
    staffMembers,
    staffAttendance,
  };
}

export async function saveSettingsDb(settings: AcademySettings): Promise<void> {
  await putItem('settings', { ...settings, id: 1 });
}

export async function saveAcademyProfileDb(profile: AcademyProfile): Promise<void> {
  await putItem('academy_profiles', profile);
}

export async function deleteAcademyProfileDb(academyId: number): Promise<void> {
  const db = await openDb();
  const [
    students,
    attendance,
    fees,
    exams,
    subjects,
    marks,
    remarks,
    templates,
    plans,
    timetable,
    notices,
    staffMembers,
    staffAttendance,
  ] = await Promise.all([
    getAllFromStore<Student>(db, 'students'),
    getAllFromStore<AttendanceRecord>(db, 'attendance'),
    getAllFromStore<FeePayment>(db, 'fee_payments'),
    getAllFromStore<Exam>(db, 'exams'),
    getAllFromStore<ExamSubject>(db, 'exam_subjects'),
    getAllFromStore<ExamMark>(db, 'exam_marks'),
    getAllFromStore<ExamRemark>(db, 'exam_remarks'),
    getAllFromStore<ClassSubjectTemplate>(db, 'class_subject_templates'),
    getAllFromStore<StudyPlan>(db, 'study_plans'),
    getAllFromStore<TimetableEntry>(db, 'timetable_entries'),
    getAllFromStore<Notice>(db, 'notices'),
    getAllFromStore<StaffMember>(db, 'staff_members'),
    getAllFromStore<StaffAttendanceRecord>(db, 'staff_attendance'),
  ]);

  const studentIds = new Set(students.filter((s) => (s.academyId ?? 1) === academyId).map((s) => s.id));
  const examIds = new Set(exams.filter((e) => (e.academyId ?? 1) === academyId).map((e) => e.id));
  const staffIds = new Set(staffMembers.filter((st) => (st.academyId ?? 1) === academyId).map((st) => st.id));

  const tx = db.transaction(
    [
      'academy_profiles',
      'students',
      'attendance',
      'fee_payments',
      'exams',
      'exam_subjects',
      'exam_marks',
      'exam_remarks',
      'class_subject_templates',
      'study_plans',
      'timetable_entries',
      'notices',
      'staff_members',
      'staff_attendance',
    ],
    'readwrite'
  );
  tx.objectStore('academy_profiles').delete(academyId);
  students.filter((s) => studentIds.has(s.id)).forEach((s) => tx.objectStore('students').delete(s.id));
  attendance.filter((a) => studentIds.has(a.studentId)).forEach((a) => tx.objectStore('attendance').delete(a.id));
  fees.filter((f) => studentIds.has(f.studentId)).forEach((f) => tx.objectStore('fee_payments').delete(f.id));
  exams.filter((e) => examIds.has(e.id)).forEach((e) => tx.objectStore('exams').delete(e.id));
  subjects.filter((sub) => examIds.has(sub.examId)).forEach((sub) => tx.objectStore('exam_subjects').delete(sub.id));
  marks
    .filter((m) => examIds.has(m.examId) || studentIds.has(m.studentId))
    .forEach((m) => tx.objectStore('exam_marks').delete(m.id));
  remarks
    .filter((r) => examIds.has(r.examId) || studentIds.has(r.studentId))
    .forEach((r) => tx.objectStore('exam_remarks').delete(r.id));
  templates.filter((t) => t.academyId === academyId).forEach((t) => tx.objectStore('class_subject_templates').delete(t.id));
  plans.filter((p) => p.academyId === academyId).forEach((p) => tx.objectStore('study_plans').delete(p.id));
  timetable.filter((t) => (t.academyId ?? 1) === academyId).forEach((t) => tx.objectStore('timetable_entries').delete(t.id));
  notices.filter((n) => (n.academyId ?? 1) === academyId).forEach((n) => tx.objectStore('notices').delete(n.id));
  staffMembers.filter((st) => staffIds.has(st.id)).forEach((st) => tx.objectStore('staff_members').delete(st.id));
  staffAttendance.filter((a) => staffIds.has(a.staffId)).forEach((a) => tx.objectStore('staff_attendance').delete(a.id));

  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function saveStudentDb(student: Student): Promise<void> {
  await putItem('students', student);
}

export async function deleteStudentCascadeDb(studentId: number): Promise<void> {
  const db = await openDb();
  const [attendance, fees, marks, remarks] = await Promise.all([
    getAllFromStore<AttendanceRecord>(db, 'attendance'),
    getAllFromStore<FeePayment>(db, 'fee_payments'),
    getAllFromStore<ExamMark>(db, 'exam_marks'),
    getAllFromStore<ExamRemark>(db, 'exam_remarks'),
  ]);
  const tx = db.transaction(['students', 'attendance', 'fee_payments', 'exam_marks', 'exam_remarks'], 'readwrite');
  tx.objectStore('students').delete(studentId);
  attendance.filter((a) => a.studentId === studentId).forEach((a) => tx.objectStore('attendance').delete(a.id));
  fees.filter((f) => f.studentId === studentId).forEach((f) => tx.objectStore('fee_payments').delete(f.id));
  marks.filter((m) => m.studentId === studentId).forEach((m) => tx.objectStore('exam_marks').delete(m.id));
  remarks.filter((r) => r.studentId === studentId).forEach((r) => tx.objectStore('exam_remarks').delete(r.id));
  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function upsertAttendanceDb(record: AttendanceRecord): Promise<void> {
  await putItem('attendance', record);
}

export async function upsertFeePaymentDb(payment: FeePayment): Promise<void> {
  await putItem('fee_payments', payment);
}

export async function deleteFeePaymentDb(id: number): Promise<void> {
  await deleteItem('fee_payments', id);
}

export async function saveExamDb(exam: Exam): Promise<void> {
  await putItem('exams', exam);
}

export async function deleteExamCascadeDb(examId: number): Promise<void> {
  const db = await openDb();
  const [subjects, marks, remarks] = await Promise.all([
    getAllFromStore<ExamSubject>(db, 'exam_subjects'),
    getAllFromStore<ExamMark>(db, 'exam_marks'),
    getAllFromStore<ExamRemark>(db, 'exam_remarks'),
  ]);
  const tx = db.transaction(['exams', 'exam_subjects', 'exam_marks', 'exam_remarks'], 'readwrite');
  tx.objectStore('exams').delete(examId);
  subjects.filter((s) => s.examId === examId).forEach((s) => tx.objectStore('exam_subjects').delete(s.id));
  marks.filter((m) => m.examId === examId).forEach((m) => tx.objectStore('exam_marks').delete(m.id));
  remarks.filter((r) => r.examId === examId).forEach((r) => tx.objectStore('exam_remarks').delete(r.id));
  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function saveExamSubjectDb(subject: ExamSubject): Promise<void> {
  await putItem('exam_subjects', subject);
}

export async function upsertExamMarkDb(mark: ExamMark): Promise<void> {
  await putItem('exam_marks', mark);
}

export async function upsertExamRemarkDb(remark: ExamRemark): Promise<void> {
  await putItem('exam_remarks', remark);
}

export async function saveClassSubjectDb(item: ClassSubjectTemplate): Promise<void> {
  await putItem('class_subject_templates', item);
}

export async function saveClassSubjectsBatchDb(items: ClassSubjectTemplate[]): Promise<void> {
  await putItems('class_subject_templates', items);
}

export async function deleteClassSubjectDb(id: number): Promise<void> {
  await deleteItem('class_subject_templates', id);
}

export async function saveStudyPlanDb(plan: StudyPlan): Promise<void> {
  await putItem('study_plans', plan);
}

export async function deleteStudyPlanDb(id: number): Promise<void> {
  await deleteItem('study_plans', id);
}

export async function saveTimetableEntryDb(entry: TimetableEntry): Promise<void> {
  await putItem('timetable_entries', entry);
}

export async function deleteTimetableEntryDb(id: number): Promise<void> {
  await deleteItem('timetable_entries', id);
}

export async function saveNoticeDb(notice: Notice): Promise<void> {
  await putItem('notices', notice);
}

export async function deleteNoticeDb(id: number): Promise<void> {
  await deleteItem('notices', id);
}

export async function saveUserAccountDb(user: UserAccount): Promise<void> {
  await putItem('user_accounts', user);
}

export async function deleteUserAccountDb(id: number): Promise<void> {
  if (id === 1) return;
  await deleteItem('user_accounts', id);
}

export async function saveStaffMemberDb(staff: StaffMember): Promise<void> {
  await putItem('staff_members', staff);
}

export async function deleteStaffCascadeDb(staffId: number): Promise<void> {
  const db = await openDb();
  const staffAttendance = await getAllFromStore<StaffAttendanceRecord>(db, 'staff_attendance');
  const tx = db.transaction(['staff_members', 'staff_attendance'], 'readwrite');
  tx.objectStore('staff_members').delete(staffId);
  staffAttendance.filter((a) => a.staffId === staffId).forEach((a) => tx.objectStore('staff_attendance').delete(a.id));
  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function upsertStaffAttendanceDb(record: StaffAttendanceRecord): Promise<void> {
  await putItem('staff_attendance', record);
}

export async function exportSnapshotDb(): Promise<AcademySnapshot> {
  const data = await loadFullDatabase();
  const exportedAt = new Date().toISOString().replace('T', ' ').slice(0, 19);
  const {
    adminPinHash: _h,
    adminPinSalt: _s,
    recoveryAnswerHash: _rah,
    recoveryAnswerSalt: _ras,
    recoveryKeyHash: _rkh,
    recoveryKeySalt: _rks,
    ...safeSettings
  } = data.settings;
  const updatedSettings = { ...data.settings, lastBackupDate: exportedAt };
  await saveSettingsDb(updatedSettings);

  return {
    app: 'EMS',
    version: '7.0',
    schemaVersion: 3,
    exportedAt,
    settings: { ...safeSettings, lastBackupDate: exportedAt },
    academy_profiles: data.academyProfiles,
    students: data.students,
    attendance: data.attendance,
    fee_payments: data.fees,
    exams: data.exams,
    exam_subjects: data.subjects,
    exam_marks: data.marks,
    exam_remarks: data.examRemarks,
    class_subject_templates: data.classSubjects,
    study_plans: data.studyPlans,
    timetable_entries: data.timetable,
    notices: data.notices,
    user_accounts: data.users,
    staff_members: data.staffMembers,
    staff_attendance: data.staffAttendance,
  };
}

export async function restoreSnapshotDb(snapshot: AcademySnapshot, currentSettings: AcademySettings): Promise<void> {
  const db = await openDb();
  const tx = db.transaction([...STORES], 'readwrite');
  STORES.forEach((s) => tx.objectStore(s).clear());

  const isLegacyName = (v?: string) => !!v && v.trim().toLowerCase() === ['ignite', 'science', 'academy'].join(' ');
  const isLegacyAddr = (v?: string) => !!v && v.trim().toLowerCase() === 'main science campus, lahore';
  const isLegacyNote = (v?: string) => !!v && v.trim().toLowerCase() === 'excellence in science & character';

  const mergedSettings: AcademySettings = {
    ...DEFAULT_SETTINGS,
    ...currentSettings,
    ...snapshot.settings,
    id: 1,
    academyName: isLegacyName(snapshot.settings?.academyName) ? 'EMS Education System' : (snapshot.settings?.academyName || currentSettings.academyName),
    academyAddress: isLegacyAddr(snapshot.settings?.academyAddress) ? 'Main Campus' : (snapshot.settings?.academyAddress || currentSettings.academyAddress),
    pdfHeaderNote: isLegacyNote(snapshot.settings?.pdfHeaderNote) ? 'Excellence in Education & Administration' : (snapshot.settings?.pdfHeaderNote || currentSettings.pdfHeaderNote),
    adminPinHash: currentSettings.adminPinHash,
    adminPinSalt: currentSettings.adminPinSalt,
    recoveryQuestion: currentSettings.recoveryQuestion,
    recoveryAnswerHash: currentSettings.recoveryAnswerHash,
    recoveryAnswerSalt: currentSettings.recoveryAnswerSalt,
    recoveryKeyHash: currentSettings.recoveryKeyHash,
    recoveryKeySalt: currentSettings.recoveryKeySalt,
    recoveryUpdatedAt: currentSettings.recoveryUpdatedAt,
  };

  // Backward-compatible profile migration
  const rawProfiles: AcademyProfile[] =
    snapshot.academy_profiles && snapshot.academy_profiles.length > 0
      ? snapshot.academy_profiles
      : [createDefaultAcademyProfile(mergedSettings)];
  const restoredProfiles: AcademyProfile[] = rawProfiles.map((p) => ({
    ...p,
    name: isLegacyName(p.name) ? 'EMS Education System' : p.name,
    address: isLegacyAddr(p.address) ? 'Main Campus' : p.address,
    pdfHeaderNote: isLegacyNote(p.pdfHeaderNote) ? 'Excellence in Education & Administration' : p.pdfHeaderNote,
  }));
  const defaultAcademyId = restoredProfiles[0].id;
  if (!mergedSettings.activeAcademyId || !restoredProfiles.some((a) => a.id === mergedSettings.activeAcademyId)) {
    mergedSettings.activeAcademyId = defaultAcademyId;
  }

  tx.objectStore('settings').put(mergedSettings);
  restoredProfiles.forEach((p) => tx.objectStore('academy_profiles').put(p));

  snapshot.students?.forEach((x) =>
    tx.objectStore('students').put({
      ...x,
      academyId: x.academyId ?? defaultAcademyId,
      section: x.section ?? '',
      studyGroup: x.studyGroup ?? 'Science',
    })
  );
  snapshot.attendance?.forEach((x) => tx.objectStore('attendance').put(x));
  snapshot.fee_payments?.forEach((x) => tx.objectStore('fee_payments').put(x));
  snapshot.exams?.forEach((x) =>
    tx.objectStore('exams').put({
      ...x,
      academyId: x.academyId ?? defaultAcademyId,
      examType: x.examType ?? 'MONTHLY',
      section: x.section ?? '',
      studyGroup: x.studyGroup ?? 'Science',
    })
  );
  snapshot.exam_subjects?.forEach((x) => tx.objectStore('exam_subjects').put(x));
  snapshot.exam_marks?.forEach((x) => tx.objectStore('exam_marks').put(x));
  snapshot.exam_remarks?.forEach((x) => tx.objectStore('exam_remarks').put(x));

  const templates =
    snapshot.class_subject_templates && snapshot.class_subject_templates.length > 0
      ? snapshot.class_subject_templates
      : buildAllPunjabTemplates(defaultAcademyId, 1);
  templates.forEach((x) => tx.objectStore('class_subject_templates').put(x));

  snapshot.study_plans?.forEach((x) => tx.objectStore('study_plans').put(x));
  snapshot.timetable_entries?.forEach((x) =>
    tx.objectStore('timetable_entries').put({ ...x, academyId: x.academyId ?? defaultAcademyId })
  );
  snapshot.notices?.forEach((x) =>
    tx.objectStore('notices').put({ ...x, academyId: x.academyId ?? defaultAcademyId })
  );
  snapshot.user_accounts?.forEach((x) => tx.objectStore('user_accounts').put(x));
  snapshot.staff_members?.forEach((x) =>
    tx.objectStore('staff_members').put({ ...x, academyId: x.academyId ?? defaultAcademyId })
  );
  snapshot.staff_attendance?.forEach((x) => tx.objectStore('staff_attendance').put(x));

  return new Promise((resolve, reject) => {
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}
