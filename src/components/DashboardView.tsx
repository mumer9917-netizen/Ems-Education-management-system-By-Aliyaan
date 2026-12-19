import { UserPlus, CheckSquare, Wallet, Megaphone, Trophy, CalendarClock, BookOpenCheck, GraduationCap } from 'lucide-react';
import {
  AcademyProfile,
  AcademySettings,
  AttendanceRecord,
  Exam,
  ExamMark,
  ExamSubject,
  FeePayment,
  Notice,
  Student,
  StudyPlan,
} from '../types/academy';
import { Translations } from '../i18n/translations';

interface DashboardViewProps {
  settings: AcademySettings;
  activeAcademy?: AcademyProfile;
  students: Student[];
  attendance: AttendanceRecord[];
  fees: FeePayment[];
  exams: Exam[];
  subjects: ExamSubject[];
  marks: ExamMark[];
  notices: Notice[];
  studyPlans: StudyPlan[];
  t: Translations;
  onNavigate: (tab: 'students' | 'attendance' | 'fees' | 'notices' | 'results' | 'studyPlanner' | 'classSubjects') => void;
  onOpenStudent: (id: number) => void;
}

export function DashboardView({
  settings,
  activeAcademy,
  students,
  attendance,
  fees,
  exams,
  subjects,
  marks,
  notices,
  studyPlans,
  t,
  onNavigate,
  onOpenStudent,
}: DashboardViewProps) {
  const today = new Date().toISOString().slice(0, 10);
  const currentMonth = today.slice(0, 7);

  const brandName = activeAcademy?.name || settings.academyName;
  const brandAddress = activeAcademy?.address || settings.academyAddress;
  const brandContact = activeAcademy?.contactNumber || settings.academyContact;
  const brandLogo = activeAcademy?.logoDataUrl || settings.logoDataUrl || '/ems-logo.png';
  const primaryHex = activeAcademy?.primaryColor || settings.primaryColor || '#1D4ED8';
  const secondaryHex = activeAcademy?.secondaryColor || settings.secondaryColor || '#6D28D9';
  const currency = activeAcademy?.currency || settings.currency;

  const activeStudents = students.filter((s) => s.isActive);
  const todayAtt = attendance.filter((a) => a.date === today);
  const presentToday = todayAtt.filter((a) => a.status === 'PRESENT').length;
  const absentToday = todayAtt.filter((a) => a.status === 'ABSENT').length;

  const monthlyCollection = fees
    .filter((f) => f.feeMonth === currentMonth)
    .reduce((acc, f) => acc + f.amountPaid, 0);

  const pendingFees = activeStudents.reduce((acc, s) => {
    const paid = fees.find((f) => f.studentId === s.id && f.feeMonth === currentMonth)?.amountPaid ?? 0;
    return acc + Math.max(0, s.monthlyFee - paid);
  }, 0);

  const recentAdmissions = [...students].sort((a, b) => b.createdAt - a.createdAt).slice(0, 5);
  const upcomingTests = exams.filter((e) => e.isUpcoming || e.examDate >= today).slice(0, 5);
  const upcomingTasks = studyPlans.filter((p) => !p.isCompleted).slice(0, 5);

  const topPerformers = activeStudents
    .map((student) => {
      const sMarks = marks.filter((m) => m.studentId === student.id);
      if (!sMarks.length) return null;
      const examIds = Array.from(new Set(sMarks.map((m) => m.examId)));
      const pcts = examIds
        .map((eid) => {
          const subs = subjects.filter((sub) => sub.examId === eid);
          const maxTot = subs.reduce((a, b) => a + b.totalMarks, 0);
          if (maxTot <= 0) return null;
          const obtTot = subs.reduce((a, sub) => {
            const val = sMarks.find((m) => m.examId === eid && m.subjectId === sub.id)?.obtainedMarks ?? 0;
            return a + val;
          }, 0);
          return (obtTot / maxTot) * 100;
        })
        .filter((x): x is number => x !== null);
      if (!pcts.length) return null;
      const avg = pcts.reduce((a, b) => a + b, 0) / pcts.length;
      return { student, avg };
    })
    .filter((x): x is { student: Student; avg: number } => x !== null)
    .sort((a, b) => b.avg - a.avg)
    .slice(0, 5);

  return (
    <div className="space-y-6">
      <div
        className="rounded-3xl text-white p-5 sm:p-6 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-5 shadow-2xl border border-white/25 relative overflow-hidden"
        style={{ backgroundImage: `linear-gradient(135deg, ${primaryHex}, ${secondaryHex})` }}
      >
        <div className="pointer-events-none absolute -top-16 -end-16 w-48 h-48 rounded-full bg-white/15 blur-2xl" />
        <div className="flex items-center gap-4 relative z-10 min-w-0">
          <div className="w-14 h-14 sm:w-16 sm:h-16 rounded-2xl bg-white/18 border border-white/40 p-1.5 shrink-0 shadow-lg flex items-center justify-center overflow-hidden">
            <img
              src={brandLogo}
              alt={brandName}
              referrerPolicy="no-referrer"
              className="w-full h-full object-contain rounded-xl"
            />
          </div>
          <div className="min-w-0">
            <h2 className="text-xl sm:text-2xl font-bold tracking-tight text-white text-balance leading-tight">
              {brandName}
            </h2>
            <p className="text-[13px] sm:text-sm text-white/90 mt-1 truncate">
              {brandAddress} · {brandContact}
            </p>
            {activeAcademy?.pdfHeaderNote && (
              <p className="text-xs text-white/80 mt-0.5 truncate">{activeAcademy.pdfHeaderNote}</p>
            )}
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-2 relative z-10">
          <button
            onClick={() => onNavigate('students')}
            className="h-10 inline-flex items-center justify-center gap-2 px-4 rounded-xl bg-white text-indigo-700 hover:bg-indigo-50 border border-white/60 shadow-md text-xs font-bold transition-all active:scale-[0.97] whitespace-nowrap shrink-0 cursor-pointer"
          >
            <UserPlus className="w-4 h-4 shrink-0" />
            <span>{t.actions.addStudent}</span>
          </button>
          <button
            onClick={() => onNavigate('attendance')}
            className="h-10 inline-flex items-center justify-center gap-2 px-3.5 rounded-xl bg-white/15 hover:bg-white/25 backdrop-blur-md border border-white/30 text-white text-xs font-semibold transition-all active:scale-[0.97] whitespace-nowrap shrink-0 cursor-pointer"
          >
            <CheckSquare className="w-4 h-4 shrink-0" />
            <span>{t.actions.markAttendance}</span>
          </button>
          <button
            onClick={() => onNavigate('fees')}
            className="h-10 inline-flex items-center justify-center gap-2 px-3.5 rounded-xl bg-white/15 hover:bg-white/25 backdrop-blur-md border border-white/30 text-white text-xs font-semibold transition-all active:scale-[0.97] whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Wallet className="w-4 h-4 shrink-0" />
            <span>{t.actions.collectFee}</span>
          </button>
          <button
            onClick={() => onNavigate('studyPlanner')}
            className="h-10 inline-flex items-center justify-center gap-2 px-3.5 rounded-xl bg-white/15 hover:bg-white/25 backdrop-blur-md border border-white/30 text-white text-xs font-semibold transition-all active:scale-[0.97] whitespace-nowrap shrink-0 cursor-pointer"
          >
            <BookOpenCheck className="w-4 h-4 shrink-0" />
            <span>{t.nav.studyPlanner}</span>
          </button>
          <button
            onClick={() => onNavigate('classSubjects')}
            className="h-10 inline-flex items-center justify-center gap-2 px-3.5 rounded-xl bg-white/15 hover:bg-white/25 backdrop-blur-md border border-white/30 text-white text-xs font-semibold transition-all active:scale-[0.97] whitespace-nowrap shrink-0 cursor-pointer"
          >
            <GraduationCap className="w-4 h-4 shrink-0" />
            <span>{t.nav.curriculumSubjects}</span>
          </button>
          <button
            onClick={() => onNavigate('notices')}
            className="h-10 inline-flex items-center justify-center gap-2 px-3.5 rounded-xl bg-white/15 hover:bg-white/25 backdrop-blur-md border border-white/30 text-white text-xs font-semibold transition-all active:scale-[0.97] whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Megaphone className="w-4 h-4 shrink-0" />
            <span>{t.actions.addNotice}</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <KpiCard
          label={t.dashboard.totalStudents}
          value={String(students.length)}
          sub={`${t.dashboard.activeStudents}: ${activeStudents.length}`}
        />
        <KpiCard
          label={t.dashboard.presentToday}
          value={String(presentToday)}
          sub={`${t.dashboard.absentToday}: ${absentToday} · ${today}`}
        />
        <KpiCard
          label={t.dashboard.monthlyCollection}
          value={`${currency} ${monthlyCollection.toLocaleString()}`}
          sub={currentMonth}
        />
        <KpiCard
          label={t.dashboard.pendingFees}
          value={`${currency} ${pendingFees.toLocaleString()}`}
          sub={currentMonth}
          highlightDanger={pendingFees > 0}
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <div className="rounded-2xl liquid-glass p-5 sm:p-6 space-y-3.5">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              {t.dashboard.recentAdmissions}
            </h3>
            <button
              onClick={() => onNavigate('students')}
              className="text-xs font-medium text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
            >
              {t.nav.students}
            </button>
          </div>
          {recentAdmissions.length === 0 ? (
            <p className="text-sm text-slate-500 dark:text-slate-400">{t.common.noData}</p>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {recentAdmissions.map((s) => (
                <button
                  key={s.id}
                  onClick={() => onOpenStudent(s.id)}
                  className="w-full min-h-[48px] py-2.5 flex items-center justify-between gap-3 text-start hover:bg-slate-900/[0.04] dark:hover:bg-white/[0.05] rounded-xl px-2.5 transition-colors cursor-pointer"
                >
                  <div className="min-w-0">
                    <div className="text-sm font-semibold text-slate-900 dark:text-slate-100 truncate">{s.fullName}</div>
                    <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums mt-0.5 truncate">
                      {s.className}{s.section ? ` (${s.section})` : ''} · Roll #{s.rollNumber} · {s.admissionDate}
                    </div>
                  </div>
                  <span className="text-xs font-mono font-semibold text-indigo-600 dark:text-cyan-300 tabular-nums shrink-0">
                    {s.studentCode}
                  </span>
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              {t.dashboard.topPerformers}
            </h3>
            <button
              onClick={() => onNavigate('results')}
              className="text-xs font-medium text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
            >
              {t.nav.results}
            </button>
          </div>
          {topPerformers.length === 0 ? (
            <p className="text-sm text-slate-500 dark:text-slate-400">
              Top performers appear once exam marks are entered.
            </p>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {topPerformers.map(({ student, avg }, idx) => (
                <button
                  key={student.id}
                  onClick={() => onOpenStudent(student.id)}
                  className="w-full py-2.5 flex items-center justify-between text-start hover:bg-slate-50 dark:hover:bg-slate-800/40 rounded-lg px-2 transition-colors cursor-pointer"
                >
                  <div className="flex items-center gap-2.5">
                    <Trophy className="w-4 h-4 text-amber-500 shrink-0" />
                    <div>
                      <div className="text-sm font-medium text-slate-900 dark:text-slate-100">
                        #{idx + 1} {student.fullName}
                      </div>
                      <div className="text-xs text-slate-500 dark:text-slate-400">{student.className}</div>
                    </div>
                  </div>
                  <span className="text-sm font-semibold font-mono text-violet-700 dark:text-violet-400 tabular-nums">
                    {avg.toFixed(1)}%
                  </span>
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              {t.dashboard.upcomingTests}
            </h3>
            <button
              onClick={() => onNavigate('results')}
              className="text-xs font-medium text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
            >
              {t.nav.results}
            </button>
          </div>
          {upcomingTests.length === 0 ? (
            <p className="text-sm text-slate-500 dark:text-slate-400">No upcoming tests scheduled.</p>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {upcomingTests.map((exam) => (
                <div key={exam.id} className="py-2.5 flex items-center justify-between">
                  <div className="flex items-center gap-2.5">
                    <CalendarClock className="w-4 h-4 text-blue-600 dark:text-blue-400 shrink-0" />
                    <div>
                      <div className="text-sm font-medium text-slate-900 dark:text-slate-100">{exam.title}</div>
                      <div className="text-xs text-slate-500 dark:text-slate-400">
                        {exam.className} · {exam.examType ?? 'MONTHLY'}
                      </div>
                    </div>
                  </div>
                  <span className="text-xs font-mono text-slate-600 dark:text-slate-400 tabular-nums">
                    {exam.examDate}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              {t.dashboard.upcomingStudyTasks}
            </h3>
            <button
              onClick={() => onNavigate('studyPlanner')}
              className="text-xs font-medium text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
            >
              {t.nav.studyPlanner}
            </button>
          </div>
          {upcomingTasks.length === 0 ? (
            <p className="text-sm text-slate-500 dark:text-slate-400">No pending study tasks scheduled.</p>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {upcomingTasks.map((plan) => (
                <div key={plan.id} className="py-2.5 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-sm font-medium text-slate-900 dark:text-slate-100 truncate">{plan.title}</div>
                    <div className="text-xs text-slate-500 dark:text-slate-400">
                      {plan.className} · {plan.subjectName} · {plan.priority}
                    </div>
                  </div>
                  <span className="text-xs font-mono text-slate-600 dark:text-slate-400 tabular-nums shrink-0">
                    {plan.deadline}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="lg:col-span-2 rounded-2xl liquid-glass p-5 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              {t.dashboard.latestNotices}
            </h3>
            <button
              onClick={() => onNavigate('notices')}
              className="text-xs font-medium text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
            >
              {t.nav.notices}
            </button>
          </div>
          {notices.length === 0 ? (
            <p className="text-sm text-slate-500 dark:text-slate-400">No announcements published yet.</p>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {notices.slice(0, 4).map((n) => (
                <div
                  key={n.id}
                  className="p-3.5 rounded-xl bg-white/65 dark:bg-slate-800/65 border border-slate-200/70 dark:border-white/10 space-y-1"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-sm font-medium text-slate-900 dark:text-slate-100">{n.title}</span>
                    <span className="text-xs text-violet-700 dark:text-violet-400 font-medium">{n.category}</span>
                  </div>
                  <p className="text-xs text-slate-600 dark:text-slate-400 line-clamp-2">{n.body}</p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function KpiCard({
  label,
  value,
  sub,
  highlightDanger,
}: {
  label: string;
  value: string;
  sub: string;
  highlightDanger?: boolean;
}) {
  return (
    <div className="rounded-2xl liquid-glass p-5 space-y-2 transition-transform hover:-translate-y-0.5">
      <div className="text-[13px] font-medium text-slate-600 dark:text-slate-400 truncate">{label}</div>
      <div
        className={`text-2xl sm:text-[26px] font-bold tracking-tight tabular-nums leading-tight ${
          highlightDanger ? 'text-red-600 dark:text-red-400' : 'text-slate-900 dark:text-white'
        }`}
      >
        {value}
      </div>
      <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums truncate">{sub}</div>
    </div>
  );
}
