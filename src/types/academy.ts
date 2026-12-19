export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LEAVE';
export type NoticeCategory = 'EXAM' | 'HOLIDAY' | 'FEE' | 'GENERAL';
export type UserRole = 'ADMIN' | 'TEACHER' | 'ACCOUNTANT';
export type Language = 'en' | 'ur';

export type ExamType =
  | 'MONTHLY'
  | 'WEEKLY'
  | 'DAILY'
  | 'REGULAR'
  | 'SURPRISE'
  | 'MIDTERM'
  | 'FINAL'
  | 'CUSTOM';

export type StudyPlanPeriod = 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'EXAM_PREP';
export type TaskPriority = 'HIGH' | 'MEDIUM' | 'LOW';

export const EXAM_TYPE_LABELS: Record<ExamType, string> = {
  MONTHLY: 'Monthly Test',
  WEEKLY: 'Weekly Test',
  DAILY: 'Daily Test',
  REGULAR: 'Regular Test',
  SURPRISE: 'Surprise Test',
  MIDTERM: 'Midterm Examination',
  FINAL: 'Final Examination',
  CUSTOM: 'Custom Examination',
};

export interface AcademyProfile {
  id: number;
  name: string;
  logoDataUrl?: string;
  profileImageDataUrl?: string;
  address: string;
  contactNumber: string;
  whatsappNumber: string;
  pdfHeaderNote: string;
  primaryColor: string;
  secondaryColor: string;
  currency: string;
  defaultMonthlyFee: number;
  passingPercentage: number;
  gradeAPlusThreshold: number;
  gradeAThreshold: number;
  gradeBThreshold: number;
  gradeCThreshold: number;
  gradeDThreshold: number;
  createdAt: number;
}

export interface Student {
  id: number;
  academyId?: number;
  studentCode: string;
  fullName: string;
  fatherName: string;
  photoDataUrl?: string;
  className: string;
  section?: string;
  studyGroup?: string;
  rollNumber: string;
  contactNumber: string;
  parentContactNumber: string;
  admissionDate: string;
  monthlyFee: number;
  address: string;
  notes: string;
  isActive: boolean;
  createdAt: number;
}

export interface AttendanceRecord {
  id: number;
  studentId: number;
  date: string;
  status: AttendanceStatus;
  remarks: string;
}

export interface FeePayment {
  id: number;
  studentId: number;
  feeMonth: string;
  totalFee: number;
  amountPaid: number;
  remainingBalance: number;
  paymentDate: string;
  receiptNumber: string;
  notes: string;
}

export interface Exam {
  id: number;
  academyId?: number;
  title: string;
  examType?: ExamType;
  examDate: string;
  className: string;
  section?: string;
  studyGroup?: string;
  isUpcoming: boolean;
  createdAt: number;
}

export interface ExamSubject {
  id: number;
  examId: number;
  subjectName: string;
  totalMarks: number;
}

export interface ExamMark {
  id: number;
  examId: number;
  subjectId: number;
  studentId: number;
  obtainedMarks: number;
}

export interface ExamRemark {
  id: number;
  examId: number;
  studentId: number;
  remarks: string;
}

export interface ClassSubjectTemplate {
  id: number;
  academyId: number;
  className: string;
  studyGroup: string;
  subjectName: string;
  maxMarks: number;
  isCompulsory: boolean;
  courseCode?: string;
}

export interface StudyPlan {
  id: number;
  academyId: number;
  period: StudyPlanPeriod;
  className: string;
  studentId?: number | null;
  subjectName: string;
  chapter: string;
  title: string;
  description: string;
  deadline: string;
  priority: TaskPriority;
  isCompleted: boolean;
  createdAt: number;
}

export interface TimetableEntry {
  id: number;
  academyId?: number;
  className: string;
  dayOfWeek: string;
  subjectName: string;
  teacherName: string;
  startTime: string;
  endTime: string;
}

export interface Notice {
  id: number;
  academyId?: number;
  title: string;
  body: string;
  category: NoticeCategory;
  createdAt: number;
}

export interface UserAccount {
  id: number;
  username: string;
  displayName: string;
  role: UserRole;
  passwordHash: string;
  passwordSalt: string;
  isActive: boolean;
  createdAt: number;
}

export interface StaffMember {
  id: number;
  academyId: number;
  name: string;
  fatherOrHusbandName: string;
  cnic: string;
  phoneNumber: string;
  whatsappNumber: string;
  email: string;
  address: string;
  qualification: string;
  specialization: string;
  designation: string;
  assignedSubjects: string;
  assignedClasses: string;
  joiningDate: string;
  monthlySalary: number;
  salaryType: string;
  status: 'Active' | 'On Leave' | 'Inactive';
  notes: string;
  createdAt: number;
}

export interface StaffAttendanceRecord {
  id: number;
  staffId: number;
  date: string;
  status: AttendanceStatus;
  remarks: string;
}

export interface AcademySettings {
  id: number;
  activeAcademyId?: number;
  academyName: string;
  academyContact: string;
  academyAddress: string;
  whatsappNumber?: string;
  pdfHeaderNote?: string;
  logoDataUrl?: string;
  profileImageDataUrl?: string;
  primaryColor?: string;
  secondaryColor?: string;
  passingPercentage?: number;
  gradeAPlusThreshold?: number;
  gradeAThreshold?: number;
  gradeBThreshold?: number;
  gradeCThreshold?: number;
  gradeDThreshold?: number;
  language: Language;
  isDarkMode: boolean;
  currency: string;
  defaultMonthlyFee: number;
  sessionTimeoutMinutes: number;
  lastBackupDate: string;
  adminPinHash: string;
  adminPinSalt: string;
  recoveryQuestion?: string;
  recoveryAnswerHash?: string;
  recoveryAnswerSalt?: string;
  recoveryKeyHash?: string;
  recoveryKeySalt?: string;
  recoveryUpdatedAt?: number;
}

export interface AcademySnapshot {
  app: string;
  version: string;
  schemaVersion: number;
  exportedAt: string;
  settings: Omit<
    AcademySettings,
    | 'adminPinHash'
    | 'adminPinSalt'
    | 'recoveryAnswerHash'
    | 'recoveryAnswerSalt'
    | 'recoveryKeyHash'
    | 'recoveryKeySalt'
  >;
  academy_profiles?: AcademyProfile[];
  students: Student[];
  attendance: AttendanceRecord[];
  fee_payments: FeePayment[];
  exams: Exam[];
  exam_subjects: ExamSubject[];
  exam_marks: ExamMark[];
  exam_remarks?: ExamRemark[];
  class_subject_templates?: ClassSubjectTemplate[];
  study_plans?: StudyPlan[];
  timetable_entries: TimetableEntry[];
  notices: Notice[];
  user_accounts: UserAccount[];
  staff_members?: StaffMember[];
  staff_attendance?: StaffAttendanceRecord[];
}
