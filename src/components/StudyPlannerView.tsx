import { FormEvent, useMemo, useState } from 'react';
import { Calendar, CheckCircle2, Circle, Pencil, Plus, Trash2 } from 'lucide-react';
import { Student, StudyPlan, StudyPlanPeriod, TaskPriority } from '../types/academy';
import { ALL_CLASSES } from '../utils/punjabCurriculum';

interface StudyPlannerViewProps {
  academyId: number;
  studyPlans: StudyPlan[];
  students: Student[];
  onSavePlan: (plan: Omit<StudyPlan, 'id' | 'createdAt'>, existingId?: number) => Promise<void>;
  onToggleComplete: (plan: StudyPlan) => Promise<void>;
  onDeletePlan: (id: number) => Promise<void>;
}

const PERIOD_LABELS: Record<StudyPlanPeriod, string> = {
  DAILY: 'Daily',
  WEEKLY: 'Weekly',
  MONTHLY: 'Monthly',
  EXAM_PREP: 'Exam Prep',
};

export function StudyPlannerView({
  academyId,
  studyPlans,
  students,
  onSavePlan,
  onToggleComplete,
  onDeletePlan,
}: StudyPlannerViewProps) {
  const [periodFilter, setPeriodFilter] = useState<StudyPlanPeriod | 'ALL'>('ALL');
  const [classFilter, setClassFilter] = useState('ALL');
  const [statusFilter, setStatusFilter] = useState<'ALL' | 'PENDING' | 'COMPLETED'>('ALL');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<StudyPlan | null>(null);

  const classOptions = useMemo(() => {
    const set = new Set<string>([...ALL_CLASSES, ...students.map((s) => s.className), ...studyPlans.map((p) => p.className)]);
    return Array.from(set);
  }, [students, studyPlans]);

  const filtered = useMemo(() => {
    return studyPlans
      .filter((p) => {
        if (periodFilter !== 'ALL' && p.period !== periodFilter) return false;
        if (classFilter !== 'ALL' && p.className !== classFilter) return false;
        if (statusFilter === 'PENDING' && p.isCompleted) return false;
        if (statusFilter === 'COMPLETED' && !p.isCompleted) return false;
        return true;
      })
      .sort((a, b) => {
        if (a.isCompleted !== b.isCompleted) return a.isCompleted ? 1 : -1;
        return a.deadline.localeCompare(b.deadline);
      });
  }, [studyPlans, periodFilter, classFilter, statusFilter]);

  const completedCount = studyPlans.filter((p) => p.isCompleted).length;
  const remainingCount = studyPlans.length - completedCount;
  const progressPct = studyPlans.length > 0 ? Math.round((completedCount / studyPlans.length) * 100) : 0;

  return (
    <div className="space-y-5">
      <div className="rounded-2xl liquid-glass p-5 space-y-3">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-slate-900 dark:text-slate-100">
              Study Planner & Exam Preparation Schedules
            </h2>
            <p className="text-xs text-slate-500 dark:text-slate-400 tabular-nums mt-0.5">
              Completed: {completedCount} · Remaining: {remainingCount} · Progress: {progressPct}%
            </p>
          </div>
          <div className="flex items-center gap-3">
            <span className="inline-flex items-center px-3 py-1 rounded-xl bg-blue-600/15 text-blue-700 dark:text-blue-300 text-xs font-bold tabular-nums">
              {progressPct}%
            </span>
            <button
              onClick={() => {
                setEditing(null);
                setModalOpen(true);
              }}
              className="h-10 inline-flex items-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
            >
              <Plus className="w-4 h-4 shrink-0" />
              <span>Add Study Task</span>
            </button>
          </div>
        </div>
        <div className="h-2.5 rounded-full bg-slate-200/80 dark:bg-slate-800 overflow-hidden">
          <div
            className="h-full rounded-full bg-gradient-to-r from-blue-700 to-violet-600 transition-all"
            style={{ width: `${progressPct}%` }}
          />
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="liquid-tab-bar">
          {(['ALL', 'DAILY', 'WEEKLY', 'MONTHLY', 'EXAM_PREP'] as const).map((p) => (
            <button
              key={p}
              onClick={() => setPeriodFilter(p)}
              className={`h-9 px-3.5 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
                periodFilter === p
                  ? 'liquid-pill-active'
                  : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
              }`}
            >
              {p === 'ALL' ? 'All Plans' : PERIOD_LABELS[p]}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <select
            value={classFilter}
            onChange={(e) => setClassFilter(e.target.value)}
            className="h-10 px-3.5 rounded-xl liquid-input text-xs font-semibold cursor-pointer"
          >
            <option value="ALL">All Classes</option>
            {classOptions.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>

          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value as 'ALL' | 'PENDING' | 'COMPLETED')}
            className="h-10 px-3.5 rounded-xl liquid-input text-xs font-semibold cursor-pointer"
          >
            <option value="ALL">All Status</option>
            <option value="PENDING">Pending ({remainingCount})</option>
            <option value="COMPLETED">Completed ({completedCount})</option>
          </select>
        </div>
      </div>

      <div className="rounded-2xl liquid-glass divide-y divide-slate-200/70 dark:divide-white/10">
        {filtered.length === 0 ? (
          <div className="p-10 text-center text-sm text-slate-500 dark:text-slate-400">
            No study tasks match this filter. Click <strong>Add Study Task</strong> to create daily, weekly, monthly, or exam preparation schedules.
          </div>
        ) : (
          filtered.map((plan) => {
            const student = plan.studentId ? students.find((s) => s.id === plan.studentId) : null;
            const priorityTone =
              plan.priority === 'HIGH'
                ? 'text-red-600 dark:text-red-400'
                : plan.priority === 'MEDIUM'
                  ? 'text-amber-600 dark:text-amber-400'
                  : 'text-emerald-600 dark:text-emerald-400';

            return (
              <div key={plan.id} className="px-4 py-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <div className="flex items-start gap-3">
                  <button
                    onClick={() => onToggleComplete(plan)}
                    className="mt-0.5 text-blue-700 dark:text-blue-400 cursor-pointer shrink-0"
                    title={plan.isCompleted ? 'Mark Pending' : 'Mark Completed'}
                  >
                    {plan.isCompleted ? (
                      <CheckCircle2 className="w-5 h-5 text-emerald-600" />
                    ) : (
                      <Circle className="w-5 h-5 text-slate-400" />
                    )}
                  </button>
                  <div className="space-y-1">
                    <div
                      className={`text-sm font-semibold ${
                        plan.isCompleted ? 'line-through text-slate-400' : 'text-slate-900 dark:text-slate-100'
                      }`}
                    >
                      {plan.title}
                    </div>
                    <div className="text-xs text-slate-600 dark:text-slate-400 flex flex-wrap gap-x-2 gap-y-0.5 tabular-nums">
                      <span>{PERIOD_LABELS[plan.period]}</span>
                      <span aria-hidden="true">·</span>
                      <span>{plan.className}</span>
                      <span aria-hidden="true">·</span>
                      <span>
                        {plan.subjectName}
                        {plan.chapter ? ` (${plan.chapter})` : ''}
                      </span>
                      {student && (
                        <>
                          <span aria-hidden="true">·</span>
                          <span>Student: {student.fullName}</span>
                        </>
                      )}
                      <span aria-hidden="true">·</span>
                      <span
                        className={`px-2 py-0.5 rounded-md text-[10px] font-bold ${
                          plan.priority === 'HIGH'
                            ? 'bg-red-500/15 text-red-700 dark:text-red-300'
                            : plan.priority === 'MEDIUM'
                              ? 'bg-amber-500/15 text-amber-700 dark:text-amber-300'
                              : 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-300'
                        }`}
                      >
                        {plan.priority}
                      </span>
                    </div>
                    {plan.description && (
                      <p className="text-xs text-slate-500 dark:text-slate-400">{plan.description}</p>
                    )}
                  </div>
                </div>

                <div className="flex items-center gap-2 shrink-0 self-end sm:self-center">
                  <span className="inline-flex items-center gap-1 text-xs font-mono text-slate-600 dark:text-slate-400 tabular-nums">
                    <Calendar className="w-3.5 h-3.5" />
                    {plan.deadline}
                  </span>
                  <button
                    onClick={() => {
                      setEditing(plan);
                      setModalOpen(true);
                    }}
                    className="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 cursor-pointer"
                    title="Edit"
                  >
                    <Pencil className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => onDeletePlan(plan.id)}
                    className="p-2 rounded-lg text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 cursor-pointer"
                    title="Delete"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            );
          })
        )}
      </div>

      {modalOpen && (
        <StudyPlanModal
          academyId={academyId}
          initial={editing}
          students={students}
          classOptions={classOptions}
          onClose={() => setModalOpen(false)}
          onSave={onSavePlan}
        />
      )}
    </div>
  );
}

function StudyPlanModal({
  academyId,
  initial,
  students,
  classOptions,
  onClose,
  onSave,
}: {
  academyId: number;
  initial: StudyPlan | null;
  students: Student[];
  classOptions: string[];
  onClose: () => void;
  onSave: (plan: Omit<StudyPlan, 'id' | 'createdAt'>, existingId?: number) => Promise<void>;
}) {
  const [period, setPeriod] = useState<StudyPlanPeriod>(initial?.period ?? 'DAILY');
  const [className, setClassName] = useState(initial?.className ?? 'Class 9');
  const [studentId, setStudentId] = useState<string>(initial?.studentId ? String(initial.studentId) : '');
  const [subjectName, setSubjectName] = useState(initial?.subjectName ?? 'Physics');
  const [chapter, setChapter] = useState(initial?.chapter ?? '');
  const [title, setTitle] = useState(initial?.title ?? '');
  const [description, setDescription] = useState(initial?.description ?? '');
  const [deadline, setDeadline] = useState(initial?.deadline ?? new Date().toISOString().slice(0, 10));
  const [priority, setPriority] = useState<TaskPriority>(initial?.priority ?? 'MEDIUM');

  const classStudents = students.filter((s) => s.className === className);

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!title.trim() || !subjectName.trim() || !className.trim()) return;
    await onSave(
      {
        academyId,
        period,
        className: className.trim(),
        studentId: studentId ? Number(studentId) : null,
        subjectName: subjectName.trim(),
        chapter: chapter.trim(),
        title: title.trim(),
        description: description.trim(),
        deadline,
        priority,
        isCompleted: initial?.isCompleted ?? false,
      },
      initial?.id
    );
    onClose();
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-lg max-h-[90vh] overflow-y-auto rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-lg font-bold">{initial ? 'Edit Study Plan' : 'Create Study Plan'}</h3>
        <form onSubmit={submit} className="space-y-3">
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium mb-1">Plan Type</label>
              <select
                value={period}
                onChange={(e) => setPeriod(e.target.value as StudyPlanPeriod)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              >
                <option value="DAILY">Daily Plan</option>
                <option value="WEEKLY">Weekly Plan</option>
                <option value="MONTHLY">Monthly Plan</option>
                <option value="EXAM_PREP">Exam Preparation</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Priority</label>
              <select
                value={priority}
                onChange={(e) => setPriority(e.target.value as TaskPriority)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              >
                <option value="HIGH">High Priority</option>
                <option value="MEDIUM">Medium Priority</option>
                <option value="LOW">Low Priority</option>
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium mb-1">Class *</label>
              <select
                value={className}
                onChange={(e) => {
                  setClassName(e.target.value);
                  setStudentId('');
                }}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              >
                {classOptions.map((c) => (
                  <option key={c} value={c}>
                    {c}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Student (Optional)</label>
              <select
                value={studentId}
                onChange={(e) => setStudentId(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              >
                <option value="">Whole Class</option>
                {classStudents.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.fullName} (#{s.rollNumber})
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium mb-1">Subject *</label>
              <input
                required
                value={subjectName}
                onChange={(e) => setSubjectName(e.target.value)}
                placeholder="e.g. Chemistry"
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Chapter / Unit</label>
              <input
                value={chapter}
                onChange={(e) => setChapter(e.target.value)}
                placeholder="e.g. Chapter 3"
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium mb-1">Study Task Title *</label>
            <input
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g. Complete numericals and past paper MCQs"
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-medium mb-1">Description / Instructions</label>
            <textarea
              rows={2}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Notes, topics, or revision guide..."
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-medium mb-1">Target Deadline</label>
            <input
              type="date"
              required
              value={deadline}
              onChange={(e) => setDeadline(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
            />
          </div>

          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="h-10 px-4 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
            >
              Save Plan
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
