import { Language } from '../types/academy';

export interface Translations {
  appName: string;
  versionLabel: string;
  nav: {
    dashboard: string;
    students: string;
    attendance: string;
    fees: string;
    results: string;
    studyPlanner: string;
    curriculumSubjects: string;
    timetable: string;
    notices: string;
    staff: string;
    reports: string;
    settings: string;
    aboutEms: string;
    androidHub: string;
  };
  auth: {
    setupTitle: string;
    setupSubtitle: string;
    loginTitle: string;
    loginSubtitle: string;
    pinLabel: string;
    confirmPinLabel: string;
    createPinBtn: string;
    unlockBtn: string;
    logout: string;
    changePin: string;
    forgotPassword: string;
    recoveryTitle: string;
    recoverySubtitle: string;
    verifyIdentityStep: string;
    resetPasswordStep: string;
    securityQuestionOption: string;
    recoveryKeyOption: string;
    securityQuestionLabel: string;
    securityAnswerLabel: string;
    recoveryKeyLabel: string;
    verifyIdentityBtn: string;
    newPinLabel: string;
    confirmNewPinLabel: string;
    resetPasswordBtn: string;
    backToLogin: string;
    recoverySetupTitle: string;
    recoverySetupNote: string;
    recoveryKeyRevealTitle: string;
    recoveryKeyRevealNote: string;
    recoveryKeySavedBtn: string;
    copyKeyBtn: string;
    copied: string;
    offlineNotice: string;
    noRecoveryConfigured: string;
  };
  dashboard: {
    totalStudents: string;
    activeStudents: string;
    presentToday: string;
    absentToday: string;
    monthlyCollection: string;
    pendingFees: string;
    recentAdmissions: string;
    upcomingTests: string;
    upcomingStudyTasks: string;
    topPerformers: string;
    latestNotices: string;
    quickActions: string;
  };
  actions: {
    addStudent: string;
    markAttendance: string;
    collectFee: string;
    addNotice: string;
    addStudyPlan: string;
    loadSubjects: string;
    shareResultWhatsApp: string;
    save: string;
    cancel: string;
    edit: string;
    delete: string;
    confirm: string;
    exportPdf: string;
    sendWhatsApp: string;
    exportBackup: string;
    importBackup: string;
  };
  common: {
    searchStudents: string;
    allClasses: string;
    active: string;
    inactive: string;
    present: string;
    absent: string;
    leave: string;
    paid: string;
    balance: string;
    passed: string;
    fail: string;
    noData: string;
  };
}

export const TRANSLATIONS: Record<Language, Translations> = {
  en: {
    appName: 'EMS',
    versionLabel: 'Version 7.0',
    nav: {
      dashboard: 'Dashboard',
      students: 'Students',
      attendance: 'Attendance',
      fees: 'Fees',
      results: 'Exams & Results',
      studyPlanner: 'Study Planner',
      curriculumSubjects: 'Classes & Subjects',
      timetable: 'Timetable',
      notices: 'Notices',
      staff: 'Staff & Teachers',
      reports: 'Reports',
      settings: 'Settings & Branding',
      aboutEms: 'About EMS',
      androidHub: 'Android APK',
    },
    auth: {
      setupTitle: 'Set Administrator PIN',
      setupSubtitle: 'Create a secure administrator PIN or password (min 4 characters). Stored salted & hashed locally.',
      loginTitle: 'Unlock EMS',
      loginSubtitle: 'Enter your administrator PIN or password to access EMS — Education Management System.',
      pinLabel: 'Administrator PIN / Password',
      confirmPinLabel: 'Confirm PIN / Password',
      createPinBtn: 'Save & Enter EMS',
      unlockBtn: 'Unlock EMS',
      logout: 'Lock & Logout',
      changePin: 'Change PIN / Password',
      forgotPassword: 'Forgot Password?',
      recoveryTitle: 'Account Password Recovery',
      recoverySubtitle: 'Verify your identity using a local recovery method before setting a new PIN or password.',
      verifyIdentityStep: 'Step 1 of 2 · Verify Identity',
      resetPasswordStep: 'Step 2 of 2 · Set New Password',
      securityQuestionOption: 'Security Question',
      recoveryKeyOption: 'Backup Recovery Key',
      securityQuestionLabel: 'Security Question',
      securityAnswerLabel: 'Recovery Answer',
      recoveryKeyLabel: 'Backup Recovery Key (EMS-XXXX-XXXX-XXXX)',
      verifyIdentityBtn: 'Verify Identity',
      newPinLabel: 'New PIN / Password (min 4 chars)',
      confirmNewPinLabel: 'Confirm New PIN / Password',
      resetPasswordBtn: 'Reset Password',
      backToLogin: 'Back to Login',
      recoverySetupTitle: 'Offline Password Recovery Setup',
      recoverySetupNote: 'Required so you can recover access if you forget your PIN. EMS works offline and never sends email or SMS codes.',
      recoveryKeyRevealTitle: 'Save Your One-Time Backup Recovery Key',
      recoveryKeyRevealNote: 'Write down or store this key safely. For your security, only a cryptographic hash is saved and this key is shown once.',
      recoveryKeySavedBtn: 'I Have Saved My Recovery Key · Enter EMS',
      copyKeyBtn: 'Copy Key',
      copied: 'Copied',
      offlineNotice: 'EMS runs 100% offline. Email/SMS verification is not active because no external messaging service is configured.',
      noRecoveryConfigured: 'No security question or backup recovery key has been configured on this device yet. Because EMS runs offline without external email/SMS reset, please sign in with your current PIN and configure recovery in Settings -> App Lock & Security.',
    },
    dashboard: {
      totalStudents: 'Total Students',
      activeStudents: 'Active Students',
      presentToday: 'Present Today',
      absentToday: 'Absent Today',
      monthlyCollection: 'Monthly Collection',
      pendingFees: 'Pending Fees',
      recentAdmissions: 'Recent Admissions',
      upcomingTests: 'Upcoming Tests',
      upcomingStudyTasks: 'Upcoming Study Tasks',
      topPerformers: 'Top Performing Students',
      latestNotices: 'Latest Notices',
      quickActions: 'Quick Actions',
    },
    actions: {
      addStudent: 'Add Student',
      markAttendance: 'Mark Attendance',
      collectFee: 'Collect Fee',
      addNotice: 'Add Notice',
      addStudyPlan: 'Add Study Task',
      loadSubjects: 'Load Class Subjects',
      shareResultWhatsApp: 'Share via WhatsApp',
      save: 'Save',
      cancel: 'Cancel',
      edit: 'Edit',
      delete: 'Delete',
      confirm: 'Confirm',
      exportPdf: 'Export PDF',
      sendWhatsApp: 'WhatsApp Reminder',
      exportBackup: 'Export JSON Backup',
      importBackup: 'Restore From Backup',
    },
    common: {
      searchStudents: 'Search by student name, father name, or roll number...',
      allClasses: 'All Classes',
      active: 'Active',
      inactive: 'Inactive',
      present: 'Present',
      absent: 'Absent',
      leave: 'Leave',
      paid: 'Paid',
      balance: 'Balance',
      passed: 'PASSED',
      fail: 'FAIL',
      noData: 'No records found yet.',
    },
  },
  ur: {
    appName: 'ای ایم ایس',
    versionLabel: 'ورژن 7.0',
    nav: {
      dashboard: 'ڈیش بورڈ',
      students: 'طلباء',
      attendance: 'حاضری',
      fees: 'فیس',
      results: 'امتحانات و نتائج',
      studyPlanner: 'اسٹڈی پلانر',
      curriculumSubjects: 'کلاسز و مضامین',
      timetable: 'ٹائم ٹیبل',
      notices: 'نوٹس بورڈ',
      staff: 'اساتذہ / سٹاف',
      reports: 'رپورٹس',
      settings: 'ترتیبات و برانڈنگ',
      aboutEms: 'ای ایم ایس کے بارے میں',
      androidHub: 'اینڈرائیڈ APK',
    },
    auth: {
      setupTitle: 'ایڈمن پن مقرر کریں',
      setupSubtitle: 'محفوظ ایڈمنسٹریٹر پن یا پاس ورڈ بنائیں (کم از کم 4 حروف)۔ پاس ورڈ انکرپٹڈ شکل میں محفوظ ہوتا ہے۔',
      loginTitle: 'ای ایم ایس لاگ ان',
      loginSubtitle: 'ادارے کے ریکارڈ تک رسائی کے لیے اپنا ایڈمن پن یا پاس ورڈ درج کریں۔',
      pinLabel: 'ایڈمن پن / پاس ورڈ',
      confirmPinLabel: 'پن / پاس ورڈ کی تصدیق',
      createPinBtn: 'محفوظ کریں اور داخل ہوں',
      unlockBtn: 'ای ایم ایس کھولیں',
      logout: 'لاگ آؤٹ',
      changePin: 'پن / پاس ورڈ تبدیل کریں',
      forgotPassword: 'پاس ورڈ بھول گئے؟',
      recoveryTitle: 'اکاؤنٹ پاس ورڈ کی بحالی',
      recoverySubtitle: 'نیا پن یا پاس ورڈ مقرر کرنے سے پہلے اپنی شناخت کی تصدیق کریں۔',
      verifyIdentityStep: 'مرحلہ 1 از 2 · شناخت کی تصدیق',
      resetPasswordStep: 'مرحلہ 2 از 2 · نیا پاس ورڈ مقرر کریں',
      securityQuestionOption: 'سیکیورٹی سوال',
      recoveryKeyOption: 'ریکوری کی (Recovery Key)',
      securityQuestionLabel: 'سیکیورٹی سوال',
      securityAnswerLabel: 'ریکوری جواب',
      recoveryKeyLabel: 'بیک اپ ریکوری کی (EMS-XXXX-XXXX-XXXX)',
      verifyIdentityBtn: 'شناخت کی تصدیق کریں',
      newPinLabel: 'نیا پن / پاس ورڈ (کم از کم 4 حروف)',
      confirmNewPinLabel: 'نئے پن / پاس ورڈ کی تصدیق',
      resetPasswordBtn: 'پاس ورڈ تبدیل کریں',
      backToLogin: 'لاگ ان پر واپس جائیں',
      recoverySetupTitle: 'آف لائن پاس ورڈ ریکوری سیٹ اپ',
      recoverySetupNote: 'پاس ورڈ بھولنے کی صورت میں اکاؤنٹ بحال کرنے کے لیے ضروری ہے۔ ای ایم ایس آف لائن کام کرتا ہے اور ای میل یا ایس ایم ایس کوڈ نہیں بھیجتا۔',
      recoveryKeyRevealTitle: 'اپنی بیک اپ ریکوری کی محفوظ کریں',
      recoveryKeyRevealNote: 'اس کی کو محفوظ جگہ لکھ لیں۔ سیکیورٹی کے لیے ایپ میں صرف انکرپٹڈ ہیش محفوظ کیا جاتا ہے اور یہ کی صرف ایک بار دکھائی جاتی ہے۔',
      recoveryKeySavedBtn: 'میں نے ریکوری کی محفوظ کر لی ہے · داخل ہوں',
      copyKeyBtn: 'کاپی کریں',
      copied: 'کاپی ہو گیا',
      offlineNotice: 'ای ایم ایس مکمل طور پر آف لائن چلتا ہے، اس لیے ای میل یا ایس ایم ایس تصدیق فعال نہیں ہے۔',
      noRecoveryConfigured: 'اس ڈیوائس پر ابھی کوئی سیکیورٹی سوال یا ریکوری کی مقرر نہیں کی گئی۔ چونکہ ای ایم ایس آف لائن کام کرتا ہے، براہ کرم موجودہ پن سے لاگ ان ہو کر ترتیبات میں ریکوری سیٹ کریں۔',
    },
    dashboard: {
      totalStudents: 'کل طلباء',
      activeStudents: 'فعال طلباء',
      presentToday: 'آج حاضر',
      absentToday: 'آج غیر حاضر',
      monthlyCollection: 'ماہانہ وصولی',
      pendingFees: 'واجب الادا فیس',
      recentAdmissions: 'حالیہ داخلے',
      upcomingTests: 'آنے والے ٹیسٹ',
      upcomingStudyTasks: 'آنے والے تعلیمی اہداف',
      topPerformers: 'نمایاں طلباء',
      latestNotices: 'تازہ ترین اعلانات',
      quickActions: 'فوری اقدامات',
    },
    actions: {
      addStudent: 'نیا طالب علم',
      markAttendance: 'حاضری لگائیں',
      collectFee: 'فیس وصولی',
      addNotice: 'نیا اعلان',
      addStudyPlan: 'نیا اسٹڈی پلان',
      loadSubjects: 'مضامین لوڈ کریں',
      shareResultWhatsApp: 'واٹس ایپ پر شیئر کریں',
      save: 'محفوظ کریں',
      cancel: 'منسوخ',
      edit: 'ترمیم',
      delete: 'حذف کریں',
      confirm: 'تصدیق کریں',
      exportPdf: 'پی ڈی ایف بنائیں',
      sendWhatsApp: 'واٹس ایپ یاد دہانی',
      exportBackup: 'مکمل بیک اپ محفوظ کریں',
      importBackup: 'بیک اپ سے بحال کریں',
    },
    common: {
      searchStudents: 'طالب علم، والد کا نام یا رول نمبر تلاش کریں...',
      allClasses: 'تمام کلاسز',
      active: 'فعال',
      inactive: 'غیر فعال',
      present: 'حاضر',
      absent: 'غیر حاضر',
      leave: 'رخصت',
      paid: 'ادا شدہ',
      balance: 'بقایا',
      passed: 'کامیاب',
      fail: 'ناکام',
      noData: 'ابھی تک کوئی ریکارڈ موجود نہیں ہے۔',
    },
  },
};
