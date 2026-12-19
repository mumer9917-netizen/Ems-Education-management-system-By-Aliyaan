import { FormEvent, useMemo, useState } from 'react';
import { BookOpen, Pencil, Plus, RotateCcw, Trash2 } from 'lucide-react';
import { ClassSubjectTemplate } from '../types/academy';
import { ALL_CLASSES, STUDY_GROUPS, suggestedGroupsForClass } from '../utils/punjabCurriculum';

interface ClassSubjectsViewProps {
  academyId: number;
  templates: ClassSubjectTemplate[];
  onSaveSubject: (item: Omit<ClassSubjectTemplate, 'id'>, existingId?: number) => Promise<void>;
  onDeleteSubject: (id: number) => Promise<void>;
  onResetPunjabDefaults: (className: string, studyGroup: string) => Promise<void>;
}

export function ClassSubjectsView({
  academyId,
  templates,
  onSaveSubject,
  onDeleteSubject,
  onResetPunjabDefaults,
}: ClassSubjectsViewProps) {
  const [selectedClass, setSelectedClass] = useState('Class 9');
  const availableGroups = useMemo(() => {
    const suggested = suggestedGroupsForClass(selectedClass);
    const existing = templates.filter((t) => t.className === selectedClass).map((t) => t.studyGroup);
    return Array.from(new Set([...suggested, ...existing, ...STUDY_GROUPS]));
  }, [selectedClass, templates]);

  const [selectedGroup, setSelectedGroup] = useState('Science');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<ClassSubjectTemplate | null>(null);

  const activeGroup = availableGroups.includes(selectedGroup) ? selectedGroup : availableGroups[0];

  const matchingSubjects = useMemo(
    () =>
      templates.filter(
        (t) => t.className === selectedClass && t.studyGroup.toLowerCase() === activeGroup.toLowerCase()
      ),
    [templates, selectedClass, activeGroup]
  );

  return (
    <div className="space-y-5">
      <div className="rounded-2xl liquid-glass p-5 space-y-4">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-slate-900 dark:text-slate-100">
              Class &amp; Subject Curriculum (Nursery – AIOU / BS)
            </h2>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Configured with Punjab &amp; AIOU curriculum defaults. Customize subjects, course codes, max marks, and study groups.
            </p>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <button
              onClick={() => onResetPunjabDefaults(selectedClass, activeGroup)}
              className="h-10 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
            >
              <RotateCcw className="w-3.5 h-3.5 shrink-0" />
              <span>Load Curriculum Defaults</span>
            </button>
            <button
              onClick={() => {
                setEditing(null);
                setModalOpen(true);
              }}
              className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
            >
              <Plus className="w-4 h-4 text-white shrink-0" />
              <span>Add Subject</span>
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div>
            <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Select Class</label>
            <select
              value={selectedClass}
              onChange={(e) => {
                const nextCls = e.target.value;
                setSelectedClass(nextCls);
                const sugg = suggestedGroupsForClass(nextCls);
                if (!sugg.includes(selectedGroup)) setSelectedGroup(sugg[0] ?? 'General');
              }}
              className="w-full h-10 px-3.5 rounded-xl liquid-input text-sm cursor-pointer"
            >
              {ALL_CLASSES.map((c) => (
                <option key={c} value={c}>
                  {c}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Study Group / Stream</label>
            <select
              value={activeGroup}
              onChange={(e) => setSelectedGroup(e.target.value)}
              className="w-full h-10 px-3.5 rounded-xl liquid-input text-sm cursor-pointer"
            >
              {availableGroups.map((g) => (
                <option key={g} value={g}>
                  {g}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="rounded-2xl liquid-glass divide-y divide-slate-100/80 dark:divide-slate-800/80">
        {matchingSubjects.length === 0 ? (
          <div className="p-10 text-center text-sm text-slate-500 dark:text-slate-400">
            No custom subjects configured for {selectedClass} ({activeGroup}). Click <strong>Load Punjab Defaults</strong> or <strong>Add Subject</strong>.
          </div>
        ) : (
          matchingSubjects.map((item) => (
            <div key={item.id} className="px-4 py-3.5 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <div className="w-9 h-9 rounded-xl bg-blue-50 dark:bg-blue-950/50 text-blue-700 dark:text-blue-400 flex items-center justify-center shrink-0">
                  <BookOpen className="w-4 h-4" />
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-semibold text-slate-900 dark:text-slate-100">{item.subjectName}</span>
                    {item.courseCode && (
                      <span className="px-2 py-0.5 rounded-md bg-blue-600/15 text-blue-700 dark:text-blue-300 font-mono text-[10.5px] font-bold">
                        {item.courseCode}
                      </span>
                    )}
                  </div>
                  <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                    Max Marks: {item.maxMarks} · {item.isCompulsory ? 'Compulsory' : 'Optional / Elective'}
                  </div>
                </div>
              </div>

              <div className="flex items-center gap-1.5">
                <button
                  onClick={() => {
                    setEditing(item);
                    setModalOpen(true);
                  }}
                  className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer"
                  title="Edit"
                >
                  <Pencil className="w-4 h-4" />
                </button>
                <button
                  onClick={() => onDeleteSubject(item.id)}
                  className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline text-red-600 dark:text-red-400 cursor-pointer"
                  title="Delete"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))
        )}
      </div>

      {modalOpen && (
        <SubjectTemplateModal
          academyId={academyId}
          className={selectedClass}
          studyGroup={activeGroup}
          initial={editing}
          onClose={() => setModalOpen(false)}
          onSave={onSaveSubject}
        />
      )}
    </div>
  );
}

function SubjectTemplateModal({
  academyId,
  className,
  studyGroup,
  initial,
  onClose,
  onSave,
}: {
  academyId: number;
  className: string;
  studyGroup: string;
  initial: ClassSubjectTemplate | null;
  onClose: () => void;
  onSave: (item: Omit<ClassSubjectTemplate, 'id'>, existingId?: number) => Promise<void>;
}) {
  const [subjectName, setSubjectName] = useState(initial?.subjectName ?? '');
  const [courseCode, setCourseCode] = useState(initial?.courseCode ?? '');
  const [maxMarks, setMaxMarks] = useState(String(initial?.maxMarks ?? 100));
  const [isCompulsory, setIsCompulsory] = useState(initial?.isCompulsory ?? true);

  async function submit(e: FormEvent) {
    e.preventDefault();
    const num = Number(maxMarks);
    if (!subjectName.trim() || Number.isNaN(num) || num <= 0) return;
    await onSave(
      {
        academyId,
        className: initial?.className ?? className,
        studyGroup: initial?.studyGroup ?? studyGroup,
        subjectName: subjectName.trim(),
        maxMarks: num,
        isCompulsory,
        courseCode: courseCode.trim(),
      },
      initial?.id
    );
    onClose();
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-lg font-bold">
          {initial ? 'Edit Subject' : `Add Subject — ${className} (${studyGroup})`}
        </h3>
        <form onSubmit={submit} className="space-y-3">
          <div>
            <label className="block text-xs font-medium mb-1">Subject Name *</label>
            <input
              required
              value={subjectName}
              onChange={(e) => setSubjectName(e.target.value)}
              placeholder="e.g. Functional English"
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Course Code (optional, e.g. AIOU 207 / 1423)</label>
            <input
              value={courseCode}
              onChange={(e) => setCourseCode(e.target.value)}
              placeholder="e.g. 207, 1423"
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm font-mono"
            />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Maximum Marks *</label>
            <input
              type="number"
              required
              min={1}
              value={maxMarks}
              onChange={(e) => setMaxMarks(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
            />
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-700 dark:text-slate-300">
            <input type="checkbox" checked={isCompulsory} onChange={(e) => setIsCompulsory(e.target.checked)} />
            Compulsory Subject
          </label>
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
              Save Subject
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
