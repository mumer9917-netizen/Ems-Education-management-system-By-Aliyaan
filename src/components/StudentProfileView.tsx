import { useMemo } from 'react';
import { ArrowLeft, Award, FileDown, TrendingUp, User } from 'lucide-react';
import {
  AcademyProfile,
  AcademySettings,
  AttendanceRecord,
  Exam,
  ExamMark,
  ExamSubject,
  FeePayment,
  Student,
} from '../types/academy';
import { downloadStudentProfilePdf, gradeForPercentage } from '../utils/pdfReports';

interface StudentProfileViewProps {
  student: Student;
  settings: AcademySettings;
  activeAcademy?: AcademyProfile;
  attendance: AttendanceRecord[];
  fees: FeePayment[];
  exams: Exam[];
  subjects: ExamSubject[];
  marks: ExamMark[];
  onBack: () => void;
}

export function StudentProfileView({
  student,
  settings,
  activeAcademy,
  attendance,
  fees,
  exams,
  subjects,
  marks,
  onBack,
}: StudentProfileViewProps) {
  const sAttendance = attendance.filter((a) => a.studentId === student.id).sort((a, b) => b.date.localeCompare(a.date));
  const presentCount = sAttendance.filter((a) => a.status === 'PRESENT').length;
  const attPct = sAttendance.length ? ((presentCount / sAttendance.length) * 100).toFixed(1) : '0.0';
  const sFees = fees.filter((f) => f.studentId === student.id).sort((a, b) => b.feeMonth.localeCompare(a.feeMonth));

  const examHistory = useMemo(
    () =>
      exams
        .map((ex) => {
          const subs = subjects.filter((s) => s.examId === ex.id);
          const sMarks = marks.filter((m) => m.examId === ex.id && m.studentId === student.id);
          if (!subs.length || !sMarks.length) return null;
          const total = subs.reduce((a, b) => a + b.totalMarks, 0);
          const obtained = subs.reduce((a, sub) => a + (sMarks.find((m) => m.subjectId === sub.id)?.obtainedMarks ?? 0), 0);
          const pct = total > 0 ? (obtained / total) * 100 : 0;
          return { title: ex.title, date: ex.examDate, obtained, total, pct };
        })
        .filter((x): x is { title: string; date: string; obtained: number; total: number; pct: number } => x !== null)
        .sort((a, b) => b.date.localeCompare(a.date)),
    [exams, subjects, marks, student.id]
  );

  const { overallAvg, subjectAverages, strengths, weaknesses } = useMemo(() => {
    const overall = examHistory.length ? examHistory.reduce((a, b) => a + b.pct, 0) / examHistory.length : 0;
    const bySub = new Map<string, number[]>();
    marks
      .filter((m) => m.studentId === student.id)
      .forEach((m) => {
        const sub = subjects.find((s) => s.id === m.subjectId);
        if (!sub || sub.totalMarks <= 0) return;
        const pct = (m.obtainedMarks / sub.totalMarks) * 100;
        const list = bySub.get(sub.subjectName) ?? [];
        list.push(pct);
        bySub.set(sub.subjectName, list);
      });

    const subAvgs = Array.from(bySub.entries()).map(([name, list]) => ({
      name,
      avg: list.reduce((a, b) => a + b, 0) / list.length,
    }));
    return {
      overallAvg: overall,
      subjectAverages: subAvgs.sort((a, b) => b.avg - a.avg),
      strengths: subAvgs.filter((s) => s.avg >= 75).map((s) => `${s.name} (${s.avg.toFixed(0)}%)`),
      weaknesses: subAvgs.filter((s) => s.avg < 50).map((s) => `${s.name} (${s.avg.toFixed(0)}%)`),
    };
  }, [examHistory, marks, subjects, student.id]);

  const currency = activeAcademy?.currency || settings.currency;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <button
          onClick={onBack}
          className="h-9 inline-flex items-center justify-center gap-2 px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
        >
          <ArrowLeft className="w-4 h-4 shrink-0" />
          <span>Back to Students</span>
        </button>
        <button
          onClick={() =>
            downloadStudentProfilePdf(settings, student, sAttendance, sFees, examHistory, strengths, weaknesses, activeAcademy)
          }
          className="h-9 inline-flex items-center justify-center gap-2 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
        >
          <FileDown className="w-4 h-4 text-white shrink-0" />
          <span>Export Performance Report PDF</span>
        </button>
      </div>

      <div className="rounded-2xl liquid-glass p-6 flex flex-col sm:flex-row sm:items-center gap-5">
        {student.photoDataUrl ? (
          <img src={student.photoDataUrl} alt={student.fullName} className="w-20 h-20 rounded-2xl object-cover border border-slate-200 dark:border-slate-700 shrink-0" />
        ) : (
          <div className="w-20 h-20 rounded-2xl bg-blue-100 dark:bg-blue-950 text-blue-700 dark:text-blue-300 flex items-center justify-center shrink-0">
            <User className="w-9 h-9" />
          </div>
        )}
        <div className="space-y-1 flex-1">
          <h2 className="text-xl font-bold text-slate-900 dark:text-slate-100">{student.fullName}</h2>
          <p className="text-sm text-slate-600 dark:text-slate-400">
            Father: {student.fatherName} · {student.className}{student.section ? ` (${student.section})` : ''} · {student.studyGroup || 'General'} · Roll #{student.rollNumber}
          </p>
          <div className="flex flex-wrap gap-3 text-xs text-slate-500 dark:text-slate-400 tabular-nums pt-1">
            <span>ID: {student.studentCode}</span>
            <span aria-hidden="true">·</span>
            <span>Admitted: {student.admissionDate}</span>
            <span aria-hidden="true">·</span>
            <span>Monthly Fee: {currency} {student.monthlyFee.toLocaleString()}</span>
            <span aria-hidden="true">·</span>
            <span className={student.isActive ? 'text-emerald-600 font-medium' : 'text-slate-500'}>
              {student.isActive ? 'Active' : 'Inactive'}
            </span>
          </div>
        </div>
      </div>

      {/* Student Performance Report Summary */}
      <div className="rounded-2xl liquid-glass p-5 space-y-4">
        <div className="flex items-center gap-2">
          <Award className="w-5 h-5 text-violet-600 dark:text-violet-400" />
          <h3 className="text-base font-semibold">Student Performance Report</h3>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 tabular-nums">
          <div className="p-3.5 rounded-xl bg-slate-50 dark:bg-slate-800/60">
            <div className="text-xs text-slate-500">Overall Exam Average</div>
            <div className="text-xl font-bold text-blue-700 dark:text-blue-400 mt-1">
              {overallAvg.toFixed(1)}% ({gradeForPercentage(overallAvg, activeAcademy ?? settings)})
            </div>
          </div>
          <div className="p-3.5 rounded-xl bg-slate-50 dark:bg-slate-800/60">
            <div className="text-xs text-slate-500">Attendance Rate</div>
            <div className="text-xl font-bold text-emerald-600 dark:text-emerald-400 mt-1">{attPct}%</div>
          </div>
          <div className="p-3.5 rounded-xl bg-slate-50 dark:bg-slate-800/60">
            <div className="text-xs text-slate-500">Examinations Taken</div>
            <div className="text-xl font-bold text-slate-900 dark:text-slate-100 mt-1">{examHistory.length}</div>
          </div>
        </div>

        {subjectAverages.length > 0 && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-1 text-xs">
            <div className="p-3.5 rounded-xl bg-emerald-50 dark:bg-emerald-950/30 space-y-1">
              <div className="font-semibold text-emerald-700 dark:text-emerald-400">Subject Strengths (&gt;= 75%)</div>
              <p className="text-slate-700 dark:text-slate-300">
                {strengths.length ? strengths.join(', ') : 'No subjects at or above 75% yet.'}
              </p>
            </div>
            <div className="p-3.5 rounded-xl bg-red-50 dark:bg-red-950/30 space-y-1">
              <div className="font-semibold text-red-700 dark:text-red-400">Areas Needing Improvement (&lt; 50%)</div>
              <p className="text-slate-700 dark:text-slate-300">
                {weaknesses.length ? weaknesses.join(', ') : 'No subjects below 50%.'}
              </p>
            </div>
          </div>
        )}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <h3 className="text-base font-semibold">Contact & Admission Info</h3>
          <div className="space-y-2 text-sm">
            <Row label="Student Phone" value={student.contactNumber || '—'} />
            <Row label="Parent Phone" value={student.parentContactNumber || '—'} />
            <Row label="Address" value={student.address || '—'} />
            <Row label="Notes" value={student.notes || '—'} />
          </div>
        </div>

        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <h3 className="text-base font-semibold">Attendance History ({attPct}% Present)</h3>
          {sAttendance.length === 0 ? (
            <p className="text-sm text-slate-500">No attendance marked yet.</p>
          ) : (
            <div className="max-h-48 overflow-y-auto divide-y divide-slate-100 dark:divide-slate-800 text-sm">
              {sAttendance.slice(0, 15).map((a) => (
                <div key={a.id} className="py-2 flex justify-between tabular-nums">
                  <span className="font-mono text-xs text-slate-600 dark:text-slate-400">{a.date}</span>
                  <span className="font-medium">{a.status}</span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <h3 className="text-base font-semibold">Fee Payment History</h3>
          {sFees.length === 0 ? (
            <p className="text-sm text-slate-500">No fee payments recorded yet.</p>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800 text-sm">
              {sFees.map((f) => (
                <div key={f.id} className="py-2 flex justify-between tabular-nums">
                  <span>{f.feeMonth} · #{f.receiptNumber}</span>
                  <span className="font-mono">
                    Paid {currency} {f.amountPaid.toLocaleString()} · Bal {f.remainingBalance.toLocaleString()}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="rounded-2xl liquid-glass p-5 space-y-3">
          <div className="flex items-center gap-2">
            <TrendingUp className="w-4 h-4 text-blue-700 dark:text-blue-400" />
            <h3 className="text-base font-semibold">Academic Performance Trend</h3>
          </div>
          {examHistory.length === 0 ? (
            <p className="text-sm text-slate-500">No examination marks entered yet.</p>
          ) : (
            <div className="space-y-4">
              <div className="flex items-end gap-3 h-32 pt-4">
                {[...examHistory].reverse().map((ex, idx) => (
                  <div key={idx} className="flex-1 flex flex-col items-center gap-1 h-full justify-end">
                    <span className="text-xs font-mono tabular-nums text-slate-600 dark:text-slate-300">
                      {ex.pct.toFixed(0)}%
                    </span>
                    <div
                      className="w-full max-w-10 rounded-t-lg bg-gradient-to-t from-blue-700 to-violet-600"
                      style={{ height: `${Math.max(8, ex.pct)}%` }}
                    />
                    <span className="text-[11px] text-slate-500 truncate max-w-full">{ex.title}</span>
                  </div>
                ))}
              </div>
              <div className="divide-y divide-slate-100 dark:divide-slate-800 text-sm">
                {examHistory.map((ex, idx) => (
                  <div key={idx} className="py-2 flex justify-between tabular-nums">
                    <span>{ex.title} ({ex.date})</span>
                    <span className="font-mono">
                      {ex.obtained} / {ex.total} ({ex.pct.toFixed(1)}%)
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function Row({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex justify-between gap-4 py-1 border-b border-slate-100 dark:border-slate-800/60">
      <span className="text-slate-500 dark:text-slate-400">{label}</span>
      <span className="font-medium text-slate-900 dark:text-slate-100 text-end">{value}</span>
    </div>
  );
}
