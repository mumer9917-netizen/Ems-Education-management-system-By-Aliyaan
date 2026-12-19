import { ChangeEvent, FormEvent, useMemo, useState } from 'react';
import { Plus, Search, Pencil, Trash2, User } from 'lucide-react';
import { Student } from '../types/academy';
import { Translations } from '../i18n/translations';
import { ALL_CLASSES, STUDY_GROUPS, suggestedGroupsForClass } from '../utils/punjabCurriculum';

interface StudentsViewProps {
  academyId: number;
  students: Student[];
  defaultFee: number;
  currency: string;
  t: Translations;
  onSaveStudent: (student: Omit<Student, 'id' | 'studentCode' | 'createdAt'>, existingId?: number) => Promise<string | null>;
  onDeleteStudent: (id: number) => Promise<void>;
  onOpenProfile: (id: number) => void;
}

export function StudentsView({
  academyId,
  students,
  defaultFee,
  currency,
  t,
  onSaveStudent,
  onDeleteStudent,
  onOpenProfile,
}: StudentsViewProps) {
  const [query, setQuery] = useState('');
  const [classFilter, setClassFilter] = useState('ALL');
  const [sortBy, setSortBy] = useState<'name' | 'roll' | 'recent'>('name');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Student | null>(null);
  const [deleting, setDeleting] = useState<Student | null>(null);

  const classes = useMemo(
    () => Array.from(new Set([...ALL_CLASSES, ...students.map((s) => s.className)])),
    [students]
  );

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return students
      .filter((s) => {
        const matchQ =
          !q ||
          s.fullName.toLowerCase().includes(q) ||
          s.fatherName.toLowerCase().includes(q) ||
          s.rollNumber.toLowerCase().includes(q) ||
          s.studentCode.toLowerCase().includes(q);
        const matchCls = classFilter === 'ALL' || s.className === classFilter;
        return matchQ && matchCls;
      })
      .sort((a, b) => {
        if (sortBy === 'roll') return a.rollNumber.localeCompare(b.rollNumber, undefined, { numeric: true });
        if (sortBy === 'recent') return b.admissionDate.localeCompare(a.admissionDate);
        return a.fullName.localeCompare(b.fullName);
      });
  }, [students, query, classFilter, sortBy]);

  return (
    <div className="space-y-5">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div className="relative flex-1 max-w-xl">
          <Search className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={t.common.searchStudents}
            className="w-full h-11 sm:h-10 ps-10 pe-4 rounded-xl liquid-input text-sm"
          />
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <select
            value={classFilter}
            onChange={(e) => setClassFilter(e.target.value)}
            className="h-10 px-3.5 rounded-xl liquid-input text-sm cursor-pointer"
          >
            <option value="ALL">{t.common.allClasses}</option>
            {classes.map((c) => (
              <option key={c} value={c}>{c}</option>
            ))}
          </select>

          <select
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value as 'name' | 'roll' | 'recent')}
            className="h-10 px-3.5 rounded-xl liquid-input text-sm cursor-pointer"
          >
            <option value="name">Sort: Name</option>
            <option value="roll">Sort: Roll #</option>
            <option value="recent">Sort: Admission Date</option>
          </select>

          <button
            onClick={() => {
              setEditing(null);
              setModalOpen(true);
            }}
            className="h-10 inline-flex items-center justify-center gap-2 px-4 rounded-xl liquid-btn-blue text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Plus className="w-4 h-4 shrink-0" />
            <span>{t.actions.addStudent}</span>
          </button>
        </div>
      </div>

      <div className="rounded-2xl liquid-glass overflow-hidden">
        {filtered.length === 0 ? (
          <div className="p-10 text-center space-y-3">
            <p className="text-sm text-slate-500 dark:text-slate-400">{t.common.noData}</p>
            <button
              onClick={() => {
                setEditing(null);
                setModalOpen(true);
              }}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer"
            >
              <Plus className="w-3.5 h-3.5" />
              {t.actions.addStudent}
            </button>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-start">
              <thead className="border-b border-slate-200 dark:border-slate-800 text-xs text-slate-500 dark:text-slate-400">
                <tr>
                  <th className="py-3 px-4 font-medium text-start">Student</th>
                  <th className="py-3 px-4 font-medium text-start">ID & Roll</th>
                  <th className="py-3 px-4 font-medium text-start">Class & Group</th>
                  <th className="py-3 px-4 font-medium text-start">Parent Contact</th>
                  <th className="py-3 px-4 font-medium text-end">Monthly Fee</th>
                  <th className="py-3 px-4 font-medium text-start">Status</th>
                  <th className="py-3 px-4 font-medium text-end">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {filtered.map((s) => (
                  <tr key={s.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/40 transition-colors">
                    <td className="py-3 px-4">
                      <button
                        onClick={() => onOpenProfile(s.id)}
                        className="flex items-center gap-3 text-start cursor-pointer group"
                      >
                        {s.photoDataUrl ? (
                          <img src={s.photoDataUrl} alt={s.fullName} className="w-9 h-9 rounded-full object-cover shrink-0" />
                        ) : (
                          <div className="w-9 h-9 rounded-full bg-blue-100 dark:bg-blue-950 text-blue-700 dark:text-blue-300 flex items-center justify-center shrink-0">
                            <User className="w-4 h-4" />
                          </div>
                        )}
                        <div>
                          <div className="font-semibold text-slate-900 dark:text-slate-100 group-hover:text-blue-700 dark:group-hover:text-blue-400">
                            {s.fullName}
                          </div>
                          <div className="text-xs text-slate-500 dark:text-slate-400">S/D of {s.fatherName}</div>
                        </div>
                      </button>
                    </td>
                    <td className="py-3 px-4 font-mono text-xs text-slate-600 dark:text-slate-300 tabular-nums">
                      {s.studentCode} · #{s.rollNumber}
                    </td>
                    <td className="py-3 px-4 text-slate-700 dark:text-slate-300">
                      <div>{s.className}{s.section ? ` (${s.section})` : ''}</div>
                      {s.studyGroup && <div className="text-xs text-slate-500">{s.studyGroup}</div>}
                    </td>
                    <td className="py-3 px-4 font-mono text-xs text-slate-600 dark:text-slate-400 tabular-nums">
                      {s.parentContactNumber || s.contactNumber || '—'}
                    </td>
                    <td className="py-3 px-4 text-end font-mono font-medium tabular-nums">
                      {currency} {s.monthlyFee.toLocaleString()}
                    </td>
                    <td className="py-3 px-4 text-xs font-medium">
                      <span className={s.isActive ? 'text-emerald-600 dark:text-emerald-400' : 'text-slate-500'}>
                        {s.isActive ? t.common.active : t.common.inactive}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 text-end">
                      <div className="inline-flex items-center gap-1.5">
                        <button
                          onClick={() => {
                            setEditing(s);
                            setModalOpen(true);
                          }}
                          title={t.actions.edit}
                          className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer"
                        >
                          <Pencil className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() => setDeleting(s)}
                          title={t.actions.delete}
                          className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline text-red-600 dark:text-red-400 cursor-pointer"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {modalOpen && (
        <StudentFormModal
          academyId={academyId}
          initial={editing}
          defaultFee={defaultFee}
          t={t}
          onClose={() => setModalOpen(false)}
          onSave={onSaveStudent}
        />
      )}

      {deleting && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
            <h3 className="text-lg font-bold text-slate-900 dark:text-slate-100">{t.actions.delete}</h3>
            <p className="text-sm text-slate-600 dark:text-slate-300">
              Delete <strong>{deleting.fullName}</strong> ({deleting.studentCode}) and all linked attendance, fee, and exam records?
            </p>
            <div className="flex justify-end gap-2">
              <button
                onClick={() => setDeleting(null)}
                className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                {t.actions.cancel}
              </button>
              <button
                onClick={async () => {
                  await onDeleteStudent(deleting.id);
                  setDeleting(null);
                }}
                className="h-10 px-4 rounded-xl liquid-btn-danger text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                {t.actions.delete}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function StudentFormModal({
  academyId,
  initial,
  defaultFee,
  t,
  onClose,
  onSave,
}: {
  academyId: number;
  initial: Student | null;
  defaultFee: number;
  t: Translations;
  onClose: () => void;
  onSave: (student: Omit<Student, 'id' | 'studentCode' | 'createdAt'>, existingId?: number) => Promise<string | null>;
}) {
  const [fullName, setFullName] = useState(initial?.fullName ?? '');
  const [fatherName, setFatherName] = useState(initial?.fatherName ?? '');
  const [className, setClassName] = useState(initial?.className ?? 'Class 9');
  const [section, setSection] = useState(initial?.section ?? '');
  const [studyGroup, setStudyGroup] = useState(initial?.studyGroup ?? 'Science');
  const [rollNumber, setRollNumber] = useState(initial?.rollNumber ?? '');
  const [contactNumber, setContactNumber] = useState(initial?.contactNumber ?? '');
  const [parentContactNumber, setParentContactNumber] = useState(initial?.parentContactNumber ?? '');
  const [admissionDate, setAdmissionDate] = useState(initial?.admissionDate ?? new Date().toISOString().slice(0, 10));
  const [monthlyFee, setMonthlyFee] = useState(String(initial?.monthlyFee ?? defaultFee));
  const [address, setAddress] = useState(initial?.address ?? '');
  const [notes, setNotes] = useState(initial?.notes ?? '');
  const [photoDataUrl, setPhotoDataUrl] = useState<string | undefined>(initial?.photoDataUrl);
  const [isActive, setIsActive] = useState(initial?.isActive ?? true);
  const [err, setErr] = useState<string | null>(null);

  const classOptions = Array.from(new Set([...ALL_CLASSES, className].filter(Boolean)));
  const groupOptions = Array.from(new Set([...suggestedGroupsForClass(className), ...STUDY_GROUPS]));

  function handlePhoto(e: ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => setPhotoDataUrl(reader.result as string);
    reader.readAsDataURL(file);
  }

  async function submit(e: FormEvent) {
    e.preventDefault();
    const feeNum = Number(monthlyFee);
    if (!fullName.trim() || !fatherName.trim() || !className.trim() || !rollNumber.trim()) {
      setErr('Student name, father name, class, and roll number are required.');
      return;
    }
    if (Number.isNaN(feeNum) || feeNum < 0) {
      setErr('Enter a valid monthly fee.');
      return;
    }
    const saveErr = await onSave(
      {
        academyId,
        fullName: fullName.trim(),
        fatherName: fatherName.trim(),
        className: className.trim(),
        section: section.trim(),
        studyGroup: studyGroup.trim() || 'General',
        rollNumber: rollNumber.trim(),
        contactNumber: contactNumber.trim(),
        parentContactNumber: parentContactNumber.trim(),
        admissionDate,
        monthlyFee: feeNum,
        address: address.trim(),
        notes: notes.trim(),
        photoDataUrl,
        isActive,
      },
      initial?.id
    );
    if (saveErr) {
      setErr(saveErr);
    } else {
      onClose();
    }
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <form
        onSubmit={submit}
        className="w-full max-w-2xl max-h-[90vh] flex flex-col rounded-2xl liquid-glass overflow-hidden shadow-xl"
      >
        <div className="px-6 py-4 border-b border-slate-200/70 dark:border-white/10 flex items-center justify-between gap-3 shrink-0">
          <div>
            <h3 className="text-lg font-bold text-slate-900 dark:text-slate-100">
              {initial ? `${t.actions.edit} Student` : 'Student Registration'}
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Complete the 6 structured sections below to {initial ? 'update' : 'register'} the student record.
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="h-9 px-3 rounded-xl liquid-btn-outline text-xs font-semibold inline-flex items-center justify-center cursor-pointer"
          >
            Close
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-6 space-y-5">
          <FormSection number="1" title="Student Information">
            <div className="flex flex-wrap items-center gap-4 pb-1">
              {photoDataUrl ? (
                <img src={photoDataUrl} alt="Preview" className="w-16 h-16 rounded-2xl object-cover border border-slate-200 dark:border-slate-700" />
              ) : (
                <div className="w-16 h-16 rounded-2xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center">
                  <User className="w-7 h-7 text-slate-400" />
                </div>
              )}
              <div className="space-y-1">
                <label className="h-9 inline-flex items-center justify-center px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer">
                  Upload Student Photo
                  <input type="file" accept="image/*" onChange={handlePhoto} className="hidden" />
                </label>
                <p className="text-[11px] text-slate-500 dark:text-slate-400">Used on Student Profile &amp; Result Cards</p>
              </div>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 items-end">
              <Field label="Student Full Name *" value={fullName} onChange={setFullName} required />
              <label className="flex items-center justify-between px-3.5 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm text-slate-700 dark:text-slate-200 cursor-pointer">
                <span className="font-medium">Active Enrollment Status</span>
                <input type="checkbox" checked={isActive} onChange={(e) => setIsActive(e.target.checked)} className="w-4 h-4 rounded" />
              </label>
            </div>
          </FormSection>

          <FormSection number="2" title="Personal Information">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <Field label="Admission Date" type="date" value={admissionDate} onChange={setAdmissionDate} />
              <Field label="Home Address" value={address} onChange={setAddress} />
            </div>
          </FormSection>

          <FormSection number="3" title="Parent / Guardian Information">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <Field label="Father / Guardian Name *" value={fatherName} onChange={setFatherName} required />
              <Field label="Parent WhatsApp / Phone" value={parentContactNumber} onChange={setParentContactNumber} />
            </div>
          </FormSection>

          <FormSection number="4" title="Academic Information">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div className="space-y-1">
                <label className="block text-xs font-medium text-slate-600 dark:text-slate-400">Class *</label>
                <select
                  value={className}
                  onChange={(e) => {
                    const next = e.target.value;
                    setClassName(next);
                    const sugg = suggestedGroupsForClass(next);
                    if (!sugg.includes(studyGroup)) setStudyGroup(sugg[0] ?? 'General');
                  }}
                  className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm text-slate-900 dark:text-slate-100"
                >
                  {classOptions.map((c) => (
                    <option key={c} value={c}>{c}</option>
                  ))}
                </select>
              </div>
              <Field label="Roll Number *" value={rollNumber} onChange={setRollNumber} required />
              <Field label="Section (e.g. A, Morning)" value={section} onChange={setSection} />
              <div className="space-y-1">
                <label className="block text-xs font-medium text-slate-600 dark:text-slate-400">Study Group / Stream</label>
                <select
                  value={studyGroup}
                  onChange={(e) => setStudyGroup(e.target.value)}
                  className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm text-slate-900 dark:text-slate-100"
                >
                  {groupOptions.map((g) => (
                    <option key={g} value={g}>{g}</option>
                  ))}
                </select>
              </div>
            </div>
          </FormSection>

          <FormSection number="5" title="Contact & Fee Information">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <Field label="Student Contact Number" value={contactNumber} onChange={setContactNumber} />
              <Field label="Monthly Tuition Fee *" type="number" value={monthlyFee} onChange={setMonthlyFee} required />
            </div>
          </FormSection>

          <FormSection number="6" title="Additional Information">
            <div className="space-y-1">
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400">Additional Notes / Remarks</label>
              <textarea
                rows={2}
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Scholarship notes, previous school, medical info, or remarks..."
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>
          </FormSection>

          {err && (
            <p className="text-xs font-medium text-red-600 dark:text-red-400" role="alert">
              {err}
            </p>
          )}
        </div>

        <div className="px-6 py-4 border-t border-slate-200/70 dark:border-white/10 flex items-center justify-end gap-2.5 shrink-0">
          <button
            type="button"
            onClick={onClose}
            className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap"
          >
            {t.actions.cancel}
          </button>
          <button
            type="submit"
            className="h-10 px-5 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap"
          >
            {initial ? 'Update Student' : 'Admit Student'}
          </button>
        </div>
      </form>
    </div>
  );
}

function FormSection({ number, title, children }: { number: string; title: string; children: React.ReactNode }) {
  return (
    <div className="rounded-xl border border-slate-200/80 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-800/30 p-4 space-y-3">
      <div className="flex items-center gap-2">
        <span className="w-5 h-5 rounded-md bg-blue-700 text-white text-[11px] font-bold flex items-center justify-center shrink-0">
          {number}
        </span>
        <h4 className="text-xs font-bold uppercase tracking-wide text-slate-700 dark:text-slate-300">{title}</h4>
      </div>
      {children}
    </div>
  );
}

function Field({
  label,
  value,
  onChange,
  type = 'text',
  required = false,
}: {
  label: string;
  value: string;
  onChange: (v: string) => void;
  type?: string;
  required?: boolean;
}) {
  return (
    <div className="space-y-1">
      <label className="block text-xs font-medium text-slate-600 dark:text-slate-400">{label}</label>
      <input
        type={type}
        required={required}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-600"
      />
    </div>
  );
}
