import { FormEvent, useMemo, useState } from 'react';
import { FileDown, Pencil, Plus, Trash2 } from 'lucide-react';
import {
  AcademySettings,
  AttendanceRecord,
  Exam,
  ExamMark,
  ExamSubject,
  FeePayment,
  Notice,
  NoticeCategory,
  Student,
  TimetableEntry,
} from '../types/academy';
import {
  downloadAttendanceReportPdf,
  downloadExamReportPdf,
  downloadFeeSummaryPdf,
  downloadStudentListPdf,
  downloadTimetablePdf,
} from '../utils/pdfReports';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];

export function TimetableView({
  timetable,
  students,
  onSave,
  onDelete,
}: {
  timetable: TimetableEntry[];
  students: Student[];
  onSave: (entry: Omit<TimetableEntry, 'id'>, existingId?: number) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}) {
  const [day, setDay] = useState('MONDAY');
  const [classFilter, setClassFilter] = useState('ALL');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<TimetableEntry | null>(null);

  const classes = useMemo(
    () => Array.from(new Set([...students.map((s) => s.className), ...timetable.map((t) => t.className)])).sort(),
    [students, timetable]
  );

  const entries = timetable.filter(
    (e) => e.dayOfWeek === day && (classFilter === 'ALL' || e.className === classFilter)
  );

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="liquid-tab-bar">
          {DAYS.map((d) => (
            <button
              key={d}
              onClick={() => setDay(d)}
              className={`h-9 px-3.5 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
                day === d
                  ? 'liquid-pill-active'
                  : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
              }`}
            >
              {d.slice(0, 3)}
            </button>
          ))}
        </div>
        <div className="flex items-center gap-2.5">
          <select
            value={classFilter}
            onChange={(e) => setClassFilter(e.target.value)}
            className="h-10 px-3.5 rounded-xl liquid-input text-sm cursor-pointer"
          >
            <option value="ALL">All Classes</option>
            {classes.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
          <button
            onClick={() => {
              setEditing(null);
              setModalOpen(true);
            }}
            className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
          >
            <Plus className="w-4 h-4 shrink-0" />
            <span>Add Slot</span>
          </button>
        </div>
      </div>

      <div className="rounded-2xl liquid-glass divide-y divide-slate-200/70 dark:divide-white/10">
        {entries.length === 0 ? (
          <div className="p-8 text-center text-sm text-slate-500">No timetable slots scheduled for {day}.</div>
        ) : (
          entries.map((e) => (
            <div key={e.id} className="px-4 py-3.5 flex items-center justify-between gap-3">
              <div>
                <div className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                  {e.subjectName} · {e.className}
                </div>
                <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                  {e.startTime} – {e.endTime} · Teacher: {e.teacherName}
                </div>
              </div>
              <div className="flex items-center gap-1.5">
                <button
                  onClick={() => { setEditing(e); setModalOpen(true); }}
                  className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer"
                  aria-label="Edit slot"
                >
                  <Pencil className="w-4 h-4" />
                </button>
                <button
                  onClick={() => onDelete(e.id)}
                  className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline text-red-600 dark:text-red-400 cursor-pointer"
                  aria-label="Delete slot"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      {modalOpen && (
        <TimetableModal
          initial={editing}
          defaultDay={day}
          defaultClass={classFilter === 'ALL' ? (classes[0] ?? '9th Science') : classFilter}
          onClose={() => setModalOpen(false)}
          onSave={onSave}
        />
      )}
    </div>
  );
}

function TimetableModal({
  initial,
  defaultDay,
  defaultClass,
  onClose,
  onSave,
}: {
  initial: TimetableEntry | null;
  defaultDay: string;
  defaultClass: string;
  onClose: () => void;
  onSave: (entry: Omit<TimetableEntry, 'id'>, existingId?: number) => Promise<void>;
}) {
  const [className, setClassName] = useState(initial?.className ?? defaultClass);
  const [dayOfWeek, setDayOfWeek] = useState(initial?.dayOfWeek ?? defaultDay);
  const [subjectName, setSubjectName] = useState(initial?.subjectName ?? '');
  const [teacherName, setTeacherName] = useState(initial?.teacherName ?? '');
  const [startTime, setStartTime] = useState(initial?.startTime ?? '04:00 PM');
  const [endTime, setEndTime] = useState(initial?.endTime ?? '04:45 PM');

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!className.trim() || !subjectName.trim() || !teacherName.trim()) return;
    await onSave({ className: className.trim(), dayOfWeek, subjectName: subjectName.trim(), teacherName: teacherName.trim(), startTime, endTime }, initial?.id);
    onClose();
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-lg font-bold">{initial ? 'Edit Timetable Slot' : 'Add Timetable Slot'}</h3>
        <form onSubmit={submit} className="space-y-3">
          <input required value={className} onChange={(e) => setClassName(e.target.value)} placeholder="Class" className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
          <select value={dayOfWeek} onChange={(e) => setDayOfWeek(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm">
            {DAYS.map((d) => <option key={d} value={d}>{d}</option>)}
          </select>
          <input required value={subjectName} onChange={(e) => setSubjectName(e.target.value)} placeholder="Subject" className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
          <input required value={teacherName} onChange={(e) => setTeacherName(e.target.value)} placeholder="Teacher Name" className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
          <div className="grid grid-cols-2 gap-2">
            <input required value={startTime} onChange={(e) => setStartTime(e.target.value)} placeholder="Start Time" className="h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
            <input required value={endTime} onChange={(e) => setEndTime(e.target.value)} placeholder="End Time" className="h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={onClose} className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer">Cancel</button>
            <button type="submit" className="h-10 px-4 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer">Save</button>
          </div>
        </form>
      </div>
    </div>
  );
}

export function NoticesView({
  notices,
  onSave,
  onDelete,
}: {
  notices: Notice[];
  onSave: (notice: Omit<Notice, 'id' | 'createdAt'>, existingId?: number) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}) {
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Notice | null>(null);

  return (
    <div className="space-y-5">
      <div className="flex justify-between items-center gap-3">
        <h2 className="text-lg font-bold">Digital Notice Board</h2>
        <button
          onClick={() => { setEditing(null); setModalOpen(true); }}
          className="h-10 inline-flex items-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
        >
          <Plus className="w-4 h-4 shrink-0" />
          <span>Add Notice</span>
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {notices.length === 0 ? (
          <div className="md:col-span-2 rounded-2xl liquid-glass p-8 text-center text-sm text-slate-500">
            No announcements published yet.
          </div>
        ) : (
          notices.map((n) => (
            <div key={n.id} className="rounded-2xl liquid-glass p-5 space-y-2">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <div className="text-xs font-medium text-violet-700 dark:text-violet-400">
                    {n.category} · {new Date(n.createdAt).toLocaleDateString()}
                  </div>
                  <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100 mt-0.5">{n.title}</h3>
                </div>
                <div className="flex items-center gap-1">
                  <button onClick={() => { setEditing(n); setModalOpen(true); }} className="p-1.5 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 cursor-pointer">
                    <Pencil className="w-4 h-4" />
                  </button>
                  <button onClick={() => onDelete(n.id)} className="p-1.5 rounded-lg text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 cursor-pointer">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
              <p className="text-sm text-slate-600 dark:text-slate-400 whitespace-pre-line">{n.body}</p>
            </div>
          ))
        )}
      </div>

      {modalOpen && (
        <NoticeModal initial={editing} onClose={() => setModalOpen(false)} onSave={onSave} />
      )}
    </div>
  );
}

function NoticeModal({
  initial,
  onClose,
  onSave,
}: {
  initial: Notice | null;
  onClose: () => void;
  onSave: (notice: Omit<Notice, 'id' | 'createdAt'>, existingId?: number) => Promise<void>;
}) {
  const [title, setTitle] = useState(initial?.title ?? '');
  const [body, setBody] = useState(initial?.body ?? '');
  const [category, setCategory] = useState<NoticeCategory>(initial?.category ?? 'GENERAL');

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!title.trim() || !body.trim()) return;
    await onSave({ title: title.trim(), body: body.trim(), category }, initial?.id);
    onClose();
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-lg font-bold">{initial ? 'Edit Notice' : 'Publish Notice'}</h3>
        <form onSubmit={submit} className="space-y-3">
          <select value={category} onChange={(e) => setCategory(e.target.value as NoticeCategory)} className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm">
            {(['EXAM', 'HOLIDAY', 'FEE', 'GENERAL'] as NoticeCategory[]).map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
          <input required value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Announcement Title" className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
          <textarea required rows={4} value={body} onChange={(e) => setBody(e.target.value)} placeholder="Notice details..." className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={onClose} className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer">Cancel</button>
            <button type="submit" className="h-10 px-4 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer">Publish</button>
          </div>
        </form>
      </div>
    </div>
  );
}

export function ReportsView({
  settings,
  students,
  attendance,
  fees,
  exams,
  subjects,
  marks,
  timetable,
}: {
  settings: AcademySettings;
  students: Student[];
  attendance: AttendanceRecord[];
  fees: FeePayment[];
  exams: Exam[];
  subjects: ExamSubject[];
  marks: ExamMark[];
  timetable: TimetableEntry[];
}) {
  const today = new Date().toISOString().slice(0, 10);
  const month = today.slice(0, 7);

  const reports = [
    {
      title: 'Student Directory PDF',
      desc: 'All admitted students with IDs, roll numbers, classes, and fee status.',
      action: () => downloadStudentListPdf(settings, students),
    },
    {
      title: "Today's Attendance Report",
      desc: `Present, Absent, and Leave breakdown for ${today}.`,
      action: () => {
        const rows = students.filter((s) => s.isActive).map((s) => ({
          student: s,
          status: attendance.find((a) => a.studentId === s.id && a.date === today)?.status ?? 'UNMARKED',
        }));
        return downloadAttendanceReportPdf(settings, today, rows);
      },
    },
    {
      title: 'Monthly Fee Collection Report',
      desc: `All fee payments and receipt numbers collected during ${month}.`,
      action: () => {
        const lines = fees
          .filter((f) => f.feeMonth === month)
          .map((f) => {
            const st = students.find((s) => s.id === f.studentId);
            return `${f.paymentDate}  |  ${st?.fullName ?? 'Student'}  |  Paid: ${settings.currency} ${f.amountPaid}  |  Bal: ${f.remainingBalance}  |  #${f.receiptNumber}`;
          });
        return downloadFeeSummaryPdf(
          settings,
          'Fee Collection Report',
          month,
          lines.length ? lines : [`No fee payments recorded in ${month}.`]
        );
      },
    },
    {
      title: 'Pending Fee Report',
      desc: `Students with unpaid or partial balances for ${month}.`,
      action: () => {
        const lines = students
          .filter((s) => s.isActive)
          .map((s) => {
            const paid = fees.find((f) => f.studentId === s.id && f.feeMonth === month)?.amountPaid ?? 0;
            const bal = Math.max(0, s.monthlyFee - paid);
            return bal > 0
              ? `${s.fullName} (${s.className} - #${s.rollNumber})  |  Pending: ${settings.currency} ${bal}  |  Parent: ${s.parentContactNumber || '-'}`
              : null;
          })
          .filter((x): x is string => x !== null);
        return downloadFeeSummaryPdf(
          settings,
          'Pending Fee Report',
          month,
          lines.length ? lines : [`No pending fees for ${month}.`]
        );
      },
    },
    {
      title: 'Weekly Class Timetable PDF',
      desc: 'Complete weekly class schedule with subjects, teachers, and timings.',
      action: () => downloadTimetablePdf(settings, 'All Classes', timetable),
    },
  ];

  return (
    <div className="space-y-4">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {reports.map((r) => (
          <div key={r.title} className="rounded-2xl liquid-glass p-5 flex items-center justify-between gap-4">
            <div>
              <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">{r.title}</h3>
              <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{r.desc}</p>
            </div>
            <button
              onClick={r.action}
              className="h-10 inline-flex items-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
            >
              <FileDown className="w-4 h-4 shrink-0" />
              <span>Export PDF</span>
            </button>
          </div>
        ))}

        {exams[0] && (
          <div className="rounded-2xl liquid-glass p-5 flex items-center justify-between gap-4">
            <div>
              <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                Latest Exam Report ({exams[0].title})
              </h3>
              <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                Class-wise ranked performance, percentages, and grades.
              </p>
            </div>
            <button
              onClick={() => {
                const ex = exams[0];
                const subs = subjects.filter((s) => s.examId === ex.id);
                const maxTot = subs.reduce((a, b) => a + b.totalMarks, 0);
                const rows = students
                  .filter((s) => s.className === ex.className)
                  .map((student) => {
                    const obtained = subs.reduce(
                      (a, sub) =>
                        a + (marks.find((m) => m.examId === ex.id && m.subjectId === sub.id && m.studentId === student.id)?.obtainedMarks ?? 0),
                      0
                    );
                    return { student, obtained, total: maxTot, pct: maxTot > 0 ? (obtained / maxTot) * 100 : 0 };
                  })
                  .sort((a, b) => b.obtained - a.obtained)
                  .map((r, i) => ({ ...r, rank: i + 1 }));
                return downloadExamReportPdf(settings, ex, subs, rows);
              }}
              className="h-10 inline-flex items-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
            >
              <FileDown className="w-4 h-4 shrink-0" />
              <span>Export PDF</span>
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
