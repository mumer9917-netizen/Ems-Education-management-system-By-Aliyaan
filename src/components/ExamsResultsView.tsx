import { FormEvent, useMemo, useState } from 'react';
import { ChevronDown, ChevronUp, FileDown, MessageCircle, Plus, Search, Send, Trash2 } from 'lucide-react';
import {
  AcademyProfile,
  AcademySettings,
  ClassSubjectTemplate,
  EXAM_TYPE_LABELS,
  Exam,
  ExamMark,
  ExamRemark,
  ExamSubject,
  ExamType,
  Student,
} from '../types/academy';
import {
  createIndividualResultCardBlob,
  downloadExamReportPdf,
  downloadIndividualResultCardPdf,
  gradeForPercentage,
  isPassingPercentage,
} from '../utils/pdfReports';
import { ALL_CLASSES, STUDY_GROUPS, defaultSubjectsFor, suggestedGroupsForClass } from '../utils/punjabCurriculum';

interface ExamsResultsViewProps {
  settings: AcademySettings;
  activeAcademy?: AcademyProfile;
  students: Student[];
  exams: Exam[];
  subjects: ExamSubject[];
  marks: ExamMark[];
  examRemarks: ExamRemark[];
  classSubjects: ClassSubjectTemplate[];
  onCreateExam: (
    title: string,
    examType: ExamType,
    examDate: string,
    className: string,
    section: string,
    studyGroup: string,
    isUpcoming: boolean,
    subjects: { subjectName: string; totalMarks: number }[]
  ) => Promise<void>;
  onDeleteExam: (examId: number) => Promise<void>;
  onSaveMark: (examId: number, subjectId: number, studentId: number, obtainedMarks: number) => Promise<void>;
  onSaveRemark: (examId: number, studentId: number, remarks: string) => Promise<void>;
}

function ordinalRank(rank: number): string {
  const mod100 = rank % 100;
  if (mod100 >= 11 && mod100 <= 13) return `${rank}th`;
  switch (rank % 10) {
    case 1:
      return `${rank}st`;
    case 2:
      return `${rank}nd`;
    case 3:
      return `${rank}rd`;
    default:
      return `${rank}th`;
  }
}

export function ExamsResultsView({
  settings,
  activeAcademy,
  students,
  exams,
  subjects,
  marks,
  examRemarks,
  classSubjects,
  onCreateExam,
  onDeleteExam,
  onSaveMark,
  onSaveRemark,
}: ExamsResultsViewProps) {
  const [tab, setTab] = useState<'marks' | 'cards' | 'analytics'>('marks');
  const [selectedExamId, setSelectedExamId] = useState<number | null>(exams[0]?.id ?? null);
  const [createOpen, setCreateOpen] = useState(false);
  const [entryMode, setEntryMode] = useState<'table' | 'bulk'>('table');
  const [bulkSubjectId, setBulkSubjectId] = useState<number | null>(null);
  const [resultQuery, setResultQuery] = useState('');
  const [resultStatusFilter, setResultStatusFilter] = useState<'ALL' | 'PASSED' | 'FAILED'>('ALL');
  const [expandedCards, setExpandedCards] = useState<Record<number, boolean>>({});
  const [shareTarget, setShareTarget] = useState<{
    student: Student;
    rank: number;
    pct: number;
    grade: string;
    obtained: number;
    total: number;
    remark: string;
  } | null>(null);
  const [shareFeedback, setShareFeedback] = useState<string | null>(null);

  const gradeConfig = activeAcademy ?? settings;
  const passingPct = activeAcademy?.passingPercentage ?? settings.passingPercentage ?? 33;

  const selectedExam = useMemo(
    () => exams.find((e) => e.id === selectedExamId) ?? exams[0] ?? null,
    [exams, selectedExamId]
  );

  const examSubjects = useMemo(
    () => (selectedExam ? subjects.filter((s) => s.examId === selectedExam.id) : []),
    [subjects, selectedExam]
  );

  const activeBulkSubject = useMemo(
    () => examSubjects.find((s) => s.id === bulkSubjectId) ?? examSubjects[0] ?? null,
    [examSubjects, bulkSubjectId]
  );

  const classStudents = useMemo(
    () =>
      selectedExam
        ? students.filter((s) => {
            if (s.className !== selectedExam.className) return false;
            if (selectedExam.section && s.section && s.section.toLowerCase() !== selectedExam.section.toLowerCase()) {
              return false;
            }
            return true;
          })
        : [],
    [students, selectedExam]
  );

  const ranked = useMemo(() => {
    if (!selectedExam) return [];
    const total = examSubjects.reduce((a, b) => a + b.totalMarks, 0);
    return classStudents
      .map((student) => {
        const obtained = examSubjects.reduce((acc, sub) => {
          const val =
            marks.find((m) => m.examId === selectedExam.id && m.subjectId === sub.id && m.studentId === student.id)
              ?.obtainedMarks ?? 0;
          return acc + val;
        }, 0);
        const pct = total > 0 ? (obtained / total) * 100 : 0;
        return { student, obtained, total, pct };
      })
      .sort((a, b) => b.obtained - a.obtained)
      .map((row, idx) => ({ ...row, rank: idx + 1 }));
  }, [selectedExam, examSubjects, classStudents, marks]);

  const gradedRanked = useMemo(() => {
    if (!selectedExam) return [];
    const graded = ranked.filter((r) =>
      marks.some((m) => m.examId === selectedExam.id && m.studentId === r.student.id)
    );
    return graded.length ? graded : ranked;
  }, [selectedExam, ranked, marks]);

  const classAvgPct = useMemo(() => {
    if (!gradedRanked.length) return 0;
    return gradedRanked.reduce((a, b) => a + b.pct, 0) / gradedRanked.length;
  }, [gradedRanked]);

  const passCount = useMemo(
    () => gradedRanked.filter((r) => isPassingPercentage(r.pct, passingPct)).length,
    [gradedRanked, passingPct]
  );
  const failCount = gradedRanked.length - passCount;
  const passRatePct = gradedRanked.length ? (passCount / gradedRanked.length) * 100 : 0;

  const filteredCards = useMemo(() => {
    const q = resultQuery.trim().toLowerCase();
    return ranked.filter((r) => {
      const matchQ =
        !q ||
        r.student.fullName.toLowerCase().includes(q) ||
        r.student.rollNumber.toLowerCase().includes(q) ||
        r.student.studentCode.toLowerCase().includes(q);
      const passed = isPassingPercentage(r.pct, passingPct);
      const matchStatus =
        resultStatusFilter === 'ALL' ||
        (resultStatusFilter === 'PASSED' && passed) ||
        (resultStatusFilter === 'FAILED' && !passed);
      return matchQ && matchStatus;
    });
  }, [ranked, resultQuery, resultStatusFilter, passingPct]);

  const subjectAnalytics = useMemo(() => {
    if (!selectedExam) return [];
    return examSubjects.map((sub) => {
      const subMarks = marks.filter((m) => m.examId === selectedExam.id && m.subjectId === sub.id);
      const avg =
        subMarks.length && sub.totalMarks > 0
          ? (subMarks.reduce((a, b) => a + b.obtainedMarks, 0) / subMarks.length / sub.totalMarks) * 100
          : 0;
      return { name: sub.subjectName, avg };
    });
  }, [selectedExam, examSubjects, marks]);

  const classTrend = useMemo(() => {
    if (!selectedExam) return [];
    return exams
      .filter((ex) => ex.className === selectedExam.className)
      .sort((a, b) => a.examDate.localeCompare(b.examDate))
      .map((ex) => {
        const subs = subjects.filter((s) => s.examId === ex.id);
        const maxTot = subs.reduce((a, b) => a + b.totalMarks, 0);
        const exMarks = marks.filter((m) => m.examId === ex.id);
        const studentCount = new Set(exMarks.map((m) => m.studentId)).size || 1;
        const avgPct = maxTot > 0 ? (exMarks.reduce((a, b) => a + b.obtainedMarks, 0) / studentCount / maxTot) * 100 : 0;
        return { title: ex.title, avgPct };
      });
  }, [selectedExam, exams, subjects, marks]);

  function handleShareTextViaWhatsApp(
    student: Student,
    rank: number,
    obtained: number,
    total: number,
    pct: number,
    grade: string
  ) {
    if (!selectedExam) return;
    const passed = isPassingPercentage(pct, passingPct);
    const lines = examSubjects.map((sub) => {
      const obt =
        marks.find((m) => m.examId === selectedExam.id && m.subjectId === sub.id && m.studentId === student.id)
          ?.obtainedMarks ?? 0;
      return `• ${sub.subjectName}: ${obt} / ${sub.totalMarks}`;
    });
    const text = [
      `*${activeAcademy?.name || settings.academyName} — Result Card*`,
      `Exam: ${selectedExam.title} (${selectedExam.examDate})`,
      `Student: ${student.fullName} (Roll #${student.rollNumber} · ${student.className})`,
      '----------------------------',
      ...lines,
      '----------------------------',
      `Total: ${obtained} / ${total} (${pct.toFixed(1)}%)`,
      `Grade: ${grade} | Rank: ${ordinalRank(rank)} | ${passed ? 'PASS' : 'FAIL'}`,
      'نتیجہ کارڈ جاری کر دیا گیا ہے۔',
    ].join('\n');

    const rawPhone = (student.parentContactNumber || student.contactNumber).replace(/[^0-9]/g, '');
    const waUrl = rawPhone
      ? `https://wa.me/${rawPhone}?text=${encodeURIComponent(text)}`
      : `https://wa.me/?text=${encodeURIComponent(text)}`;
    const anchor = document.createElement('a');
    anchor.href = waUrl;
    anchor.target = '_blank';
    anchor.rel = 'noopener noreferrer';
    anchor.click();
  }

  async function handleShareResultViaWhatsApp(
    student: Student,
    rank: number,
    remark: string
  ) {
    if (!selectedExam) return;
    const studentMarks = marks.filter((m) => m.examId === selectedExam.id && m.studentId === student.id);
    const { blob, fileName, summaryText } = await createIndividualResultCardBlob(
      settings,
      selectedExam,
      student,
      examSubjects,
      studentMarks,
      rank,
      remark,
      activeAcademy
    );

    const file = new File([blob], fileName, { type: 'application/pdf' });
    const navWithShare = navigator as Navigator & {
      canShare?: (data: ShareData) => boolean;
    };

    if (typeof navWithShare.share === 'function' && navWithShare.canShare?.({ files: [file] })) {
      try {
        await navWithShare.share({
          title: `${student.fullName} — Result Card`,
          text: summaryText,
          files: [file],
        });
        setShareTarget(null);
        return;
      } catch {
        // Fallback cleanly below
      }
    }

    const url = URL.createObjectURL(blob);
    const dl = document.createElement('a');
    dl.href = url;
    dl.download = fileName;
    dl.click();
    URL.revokeObjectURL(url);

    const rawPhone = (student.parentContactNumber || student.contactNumber).replace(/[^0-9]/g, '');
    const encoded = encodeURIComponent(summaryText);
    const waUrl = rawPhone ? `https://wa.me/${rawPhone}?text=${encoded}` : `https://wa.me/?text=${encoded}`;
    const anchor = document.createElement('a');
    anchor.href = waUrl;
    anchor.target = '_blank';
    anchor.rel = 'noopener noreferrer';
    anchor.click();

    setShareFeedback(`PDF "${fileName}" downloaded and WhatsApp draft opened.`);
    setTimeout(() => setShareFeedback(null), 4000);
    setShareTarget(null);
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div className="liquid-tab-bar">
          {(['marks', 'cards', 'analytics'] as const).map((k) => (
            <button
              key={k}
              onClick={() => setTab(k)}
              className={`h-9 px-4 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
                tab === k
                  ? 'liquid-pill-active'
                  : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
              }`}
            >
              {k === 'marks' ? 'Enter Marks & Remarks' : k === 'cards' ? 'DMC Result Cards' : 'Analytics'}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          {exams.length > 0 && (
            <select
              value={selectedExam?.id ?? ''}
              onChange={(e) => setSelectedExamId(Number(e.target.value))}
              className="h-10 px-3.5 rounded-xl liquid-input text-sm cursor-pointer"
            >
              {exams.map((ex) => (
                <option key={ex.id} value={ex.id}>
                  {ex.title} ({ex.className} · {ex.examType ? EXAM_TYPE_LABELS[ex.examType] : 'Monthly'})
                </option>
              ))}
            </select>
          )}
          <button
            onClick={() => setCreateOpen(true)}
            className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
          >
            <Plus className="w-4 h-4 text-white shrink-0" />
            <span>Create Exam</span>
          </button>
        </div>
      </div>

      {shareFeedback && (
        <div className="rounded-xl bg-emerald-50 dark:bg-emerald-950/40 border border-emerald-200 dark:border-emerald-900 px-4 py-2.5 text-xs font-medium text-emerald-700 dark:text-emerald-300">
          {shareFeedback}
        </div>
      )}

      {!selectedExam ? (
        <div className="rounded-2xl liquid-glass p-10 text-center text-sm text-slate-500">
          No examinations created yet. Click <strong>Create Exam</strong> to create Monthly, Weekly, Daily, Surprise, Midterm, Final, or Custom tests.
        </div>
      ) : (
        <>
          {tab === 'marks' && (
            <div className="space-y-4">
              <div className="rounded-2xl liquid-glass p-4 flex flex-wrap items-center justify-between gap-3">
                <div className="space-y-1">
                  <div className="text-xs font-medium text-slate-600 dark:text-slate-300 tabular-nums">
                    {selectedExam.title} · {selectedExam.examType ? EXAM_TYPE_LABELS[selectedExam.examType] : 'Monthly Test'} ·{' '}
                    {selectedExam.className}
                    {selectedExam.section ? ` (${selectedExam.section})` : ''} · {selectedExam.studyGroup || 'General'} · Date:{' '}
                    {selectedExam.examDate}
                  </div>
                  <div className="inline-flex items-center gap-1.5 pt-1">
                    <span className="text-[11px] text-slate-500 dark:text-slate-400">Entry Mode:</span>
                    <button
                      type="button"
                      onClick={() => setEntryMode('table')}
                      className={`h-8 px-3 rounded-lg text-[11px] font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap ${
                        entryMode === 'table' ? 'liquid-btn-blue' : 'liquid-btn-outline'
                      }`}
                    >
                      All Subjects Table
                    </button>
                    <button
                      type="button"
                      onClick={() => setEntryMode('bulk')}
                      className={`h-8 px-3 rounded-lg text-[11px] font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap ${
                        entryMode === 'bulk' ? 'liquid-btn-blue' : 'liquid-btn-outline'
                      }`}
                    >
                      Bulk Class Entry
                    </button>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => downloadExamReportPdf(settings, selectedExam, examSubjects, ranked, activeAcademy)}
                    className="h-9 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap"
                  >
                    <FileDown className="w-3.5 h-3.5 shrink-0" />
                    <span>Class Result PDF</span>
                  </button>
                  <button
                    onClick={() => onDeleteExam(selectedExam.id)}
                    className="h-9 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl border border-red-300 dark:border-red-800/70 bg-red-50/70 dark:bg-red-950/30 text-red-600 dark:text-red-400 hover:bg-red-100/80 dark:hover:bg-red-950/50 text-xs font-semibold cursor-pointer whitespace-nowrap"
                  >
                    <Trash2 className="w-3.5 h-3.5 shrink-0" />
                    <span>Delete Exam</span>
                  </button>
                </div>
              </div>

              {entryMode === 'bulk' && activeBulkSubject ? (
                <div className="space-y-3">
                  <div className="flex flex-wrap gap-2">
                    {examSubjects.map((sub) => (
                      <button
                        key={sub.id}
                        type="button"
                        onClick={() => setBulkSubjectId(sub.id)}
                        className={`h-9 px-3.5 rounded-xl text-xs font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap ${
                          activeBulkSubject.id === sub.id
                            ? 'liquid-btn-blue'
                            : 'liquid-btn-outline'
                        }`}
                      >
                        {sub.subjectName} (/{sub.totalMarks})
                      </button>
                    ))}
                  </div>
                  <div className="rounded-2xl liquid-glass p-5 space-y-3">
                    <div className="text-sm font-bold text-blue-700 dark:text-blue-400">
                      Bulk Class Marks Entry — {activeBulkSubject.subjectName} (Max {activeBulkSubject.totalMarks})
                    </div>
                    {classStudents.length === 0 ? (
                      <div className="py-6 text-center text-sm text-slate-500">
                        No students enrolled in {selectedExam.className}.
                      </div>
                    ) : (
                      <div className="divide-y divide-slate-100/80 dark:divide-slate-800/80">
                        {classStudents.map((st) => {
                          const val =
                            marks.find(
                              (m) =>
                                m.examId === selectedExam.id &&
                                m.subjectId === activeBulkSubject.id &&
                                m.studentId === st.id
                            )?.obtainedMarks ?? '';
                          return (
                            <div key={st.id} className="py-2.5 flex items-center justify-between gap-3">
                              <div>
                                <div className="text-sm font-semibold">{st.fullName}</div>
                                <div className="text-xs text-slate-500">Roll #{st.rollNumber}</div>
                              </div>
                              <div className="flex items-center gap-2">
                                <input
                                  type="number"
                                  step="0.5"
                                  min={0}
                                  max={activeBulkSubject.totalMarks}
                                  value={val}
                                  onChange={(e) => {
                                    const raw = e.target.value;
                                    if (raw === '') {
                                      onSaveMark(selectedExam.id, activeBulkSubject.id, st.id, 0);
                                      return;
                                    }
                                    const num = Number(raw);
                                    if (!Number.isNaN(num)) {
                                      const clamped = Math.max(0, Math.min(activeBulkSubject.totalMarks, num));
                                      onSaveMark(selectedExam.id, activeBulkSubject.id, st.id, clamped);
                                    }
                                  }}
                                  className="w-24 px-3 py-1.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-center font-mono text-sm tabular-nums"
                                />
                                <span className="text-xs text-slate-500 font-mono">/ {activeBulkSubject.totalMarks}</span>
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    )}
                  </div>
                </div>
              ) : (
                <div className="rounded-2xl liquid-glass overflow-x-auto">
                  {classStudents.length === 0 ? (
                    <div className="p-8 text-center text-sm text-slate-500">
                      No students enrolled in {selectedExam.className}
                      {selectedExam.section ? ` (Section ${selectedExam.section})` : ''}.
                    </div>
                  ) : (
                    <table className="w-full text-sm">
                      <thead className="border-b border-slate-200/80 dark:border-slate-800 text-xs text-slate-500">
                        <tr>
                          <th className="py-3 px-4 text-start font-medium">Student</th>
                          {examSubjects.map((sub) => (
                            <th key={sub.id} className="py-3 px-3 text-center font-medium tabular-nums">
                              {sub.subjectName} (/{sub.totalMarks})
                            </th>
                          ))}
                          <th className="py-3 px-4 text-start font-medium min-w-[200px]">Teacher Remarks</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100/80 dark:divide-slate-800/80">
                        {classStudents.map((st) => {
                          const existingRemark =
                            examRemarks.find((r) => r.examId === selectedExam.id && r.studentId === st.id)?.remarks ?? '';
                          return (
                            <tr key={st.id}>
                              <td className="py-3 px-4 font-medium whitespace-nowrap">
                                {st.fullName} <span className="text-xs text-slate-500">#{st.rollNumber}</span>
                              </td>
                              {examSubjects.map((sub) => {
                                const val =
                                  marks.find(
                                    (m) => m.examId === selectedExam.id && m.subjectId === sub.id && m.studentId === st.id
                                  )?.obtainedMarks ?? '';
                                return (
                                  <td key={sub.id} className="py-2 px-3 text-center">
                                    <input
                                      type="number"
                                      step="0.5"
                                      min={0}
                                      max={sub.totalMarks}
                                      value={val}
                                      onChange={(e) => {
                                        const raw = e.target.value;
                                        if (raw === '') {
                                          onSaveMark(selectedExam.id, sub.id, st.id, 0);
                                          return;
                                        }
                                        const num = Number(raw);
                                        if (!Number.isNaN(num)) {
                                          const clamped = Math.max(0, Math.min(sub.totalMarks, num));
                                          onSaveMark(selectedExam.id, sub.id, st.id, clamped);
                                        }
                                      }}
                                      className="w-20 px-2 py-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-center font-mono text-sm tabular-nums"
                                    />
                                  </td>
                                );
                              })}
                              <td className="py-2 px-4">
                                <input
                                  key={`${selectedExam.id}-${st.id}`}
                                  type="text"
                                  defaultValue={existingRemark}
                                  onBlur={(e) => {
                                    if (e.target.value !== existingRemark) {
                                      onSaveRemark(selectedExam.id, st.id, e.target.value.trim());
                                    }
                                  }}
                                  placeholder="Add remark..."
                                  className="w-full px-2.5 py-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-xs"
                                />
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  )}
                </div>
              )}
            </div>
          )}

          {tab === 'cards' && (
            <div className="space-y-4">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <div className="relative flex-1">
                  <Search className="w-4 h-4 text-slate-400 absolute start-3 top-1/2 -translate-y-1/2" />
                  <input
                    type="text"
                    value={resultQuery}
                    onChange={(e) => setResultQuery(e.target.value)}
                    placeholder="Search student name or roll #..."
                    className="w-full h-10 ps-10 pe-3.5 rounded-xl liquid-input text-sm"
                  />
                </div>
                <div className="liquid-tab-bar">
                  {(['ALL', 'PASSED', 'FAILED'] as const).map((st) => (
                    <button
                      key={st}
                      type="button"
                      onClick={() => setResultStatusFilter(st)}
                      className={`h-9 px-3.5 rounded-xl text-xs font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap ${
                        resultStatusFilter === st
                          ? 'liquid-pill-active'
                          : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                      }`}
                    >
                      {st === 'ALL' ? 'All' : st === 'PASSED' ? 'Passed' : 'Failed'}
                    </button>
                  ))}
                </div>
              </div>

              {filteredCards.length === 0 ? (
                <div className="rounded-2xl liquid-glass p-8 text-center text-sm text-slate-500">
                  No student result cards match this filter.
                </div>
              ) : (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                  {filteredCards.map((r) => {
                    const grade = gradeForPercentage(r.pct, gradeConfig);
                    const passed = isPassingPercentage(r.pct, passingPct);
                    const remark =
                      examRemarks.find((rm) => rm.examId === selectedExam.id && rm.studentId === r.student.id)?.remarks ?? '';
                    const isExpanded = expandedCards[r.student.id] ?? r.rank === 1;
                    const delta = r.pct - classAvgPct;
                    const circumference = 2 * Math.PI * 28;
                    const strokeDashoffset = circumference - (Math.min(100, Math.max(0, r.pct)) / 100) * circumference;

                    return (
                      <div key={r.student.id} className="rounded-2xl liquid-glass p-5 space-y-4">
                        <div className="flex items-center gap-4">
                          <div className="relative w-16 h-16 shrink-0 flex items-center justify-center">
                            <svg className="w-16 h-16 -rotate-90" viewBox="0 0 64 64">
                              <circle
                                cx="32"
                                cy="32"
                                r="28"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="6"
                                className="text-slate-200 dark:text-slate-700"
                              />
                              <circle
                                cx="32"
                                cy="32"
                                r="28"
                                fill="none"
                                stroke={passed ? '#10b981' : '#ef4444'}
                                strokeWidth="6"
                                strokeLinecap="round"
                                strokeDasharray={circumference}
                                strokeDashoffset={strokeDashoffset}
                              />
                            </svg>
                            <span
                              className={`absolute text-xs font-extrabold tabular-nums ${
                                passed ? 'text-emerald-600 dark:text-emerald-400' : 'text-red-600 dark:text-red-400'
                              }`}
                            >
                              {r.pct.toFixed(0)}%
                            </span>
                          </div>

                          <div className="flex-1 min-w-0">
                            <div className="text-base font-bold text-slate-900 dark:text-slate-100 truncate">
                              {r.student.fullName}
                            </div>
                            <div className="text-xs text-slate-500 dark:text-slate-400">
                              Roll #{r.student.rollNumber} · {r.student.className}
                            </div>
                            <div className="text-xs font-semibold text-blue-700 dark:text-blue-300 tabular-nums mt-0.5">
                              Obtained: {r.obtained} / {r.total} ({r.pct.toFixed(1)}%)
                            </div>
                            <div className="text-[11px] text-slate-500 tabular-nums">
                              Class Avg: {classAvgPct.toFixed(1)}% ({delta >= 0 ? '+' : ''}
                              {delta.toFixed(1)}%)
                            </div>
                          </div>

                          <div className="flex flex-col items-end gap-1.5 shrink-0">
                            <span className="px-2.5 py-0.5 rounded-lg liquid-btn-blue text-xs font-bold">
                              Grade {grade}
                            </span>
                            <span className="px-2 py-0.5 rounded-lg bg-blue-600/15 text-blue-700 dark:text-blue-300 text-[11px] font-bold">
                              Rank {ordinalRank(r.rank)}
                            </span>
                            <span
                              className={`px-2 py-0.5 rounded-lg text-[11px] font-bold ${
                                passed
                                  ? 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-400'
                                  : 'bg-red-500/15 text-red-700 dark:text-red-400'
                              }`}
                            >
                              {passed ? 'PASSED' : 'FAILED'}
                            </span>
                          </div>
                        </div>

                        {examSubjects.length > 0 && (
                          <div className="space-y-2">
                            <button
                              type="button"
                              onClick={() =>
                                setExpandedCards((prev) => ({ ...prev, [r.student.id]: !isExpanded }))
                              }
                              className="w-full flex items-center justify-between text-xs font-semibold text-blue-700 dark:text-blue-300 cursor-pointer"
                            >
                              <span>Subject-Wise Marks Breakdown ({examSubjects.length})</span>
                              {isExpanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
                            </button>

                            {isExpanded && (
                              <div className="space-y-2 pt-2 border-t border-slate-200/70 dark:border-slate-700/70">
                                {examSubjects.map((sub) => {
                                  const obt =
                                    marks.find(
                                      (m) =>
                                        m.examId === selectedExam.id &&
                                        m.subjectId === sub.id &&
                                        m.studentId === r.student.id
                                    )?.obtainedMarks ?? 0;
                                  const subPct = sub.totalMarks > 0 ? (obt / sub.totalMarks) * 100 : 0;
                                  const subGrade = gradeForPercentage(subPct, gradeConfig);
                                  const subPass = isPassingPercentage(subPct, passingPct);
                                  return (
                                    <div key={sub.id} className="space-y-1">
                                      <div className="flex items-center justify-between text-xs tabular-nums">
                                        <span className="font-medium">{sub.subjectName}</span>
                                        <span className="flex items-center gap-2">
                                          <span className="font-semibold">
                                            {obt} / {sub.totalMarks}
                                          </span>
                                          <span
                                            className={`px-1.5 py-0.5 rounded text-[10px] font-bold ${
                                              subPct >= 75
                                                ? 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-400'
                                                : subPass
                                                ? 'bg-blue-500/15 text-blue-700 dark:text-blue-300'
                                                : 'bg-red-500/15 text-red-700 dark:text-red-400'
                                            }`}
                                          >
                                            {subGrade}
                                          </span>
                                        </span>
                                      </div>
                                      <div className="h-1.5 rounded-full bg-slate-200/80 dark:bg-slate-800 overflow-hidden">
                                        <div
                                          className={`h-full rounded-full ${
                                            subPct >= 75
                                              ? 'bg-emerald-500'
                                              : subPass
                                              ? 'bg-blue-600'
                                              : 'bg-red-500'
                                          }`}
                                          style={{ width: `${Math.min(100, subPct)}%` }}
                                        />
                                      </div>
                                    </div>
                                  );
                                })}
                                {remark && (
                                  <div className="text-xs text-slate-600 dark:text-slate-300 pt-1">
                                    <strong>Teacher Remarks:</strong> {remark}
                                  </div>
                                )}
                              </div>
                            )}
                          </div>
                        )}

                        <div className="flex flex-wrap items-center gap-2 pt-1">
                          <button
                            onClick={() =>
                              downloadIndividualResultCardPdf(
                                settings,
                                selectedExam,
                                r.student,
                                examSubjects,
                                marks.filter((m) => m.examId === selectedExam.id && m.studentId === r.student.id),
                                r.rank,
                                remark,
                                activeAcademy
                              )
                            }
                            className="h-9 flex-1 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap"
                          >
                            <FileDown className="w-3.5 h-3.5 text-white shrink-0" />
                            <span>DMC PDF</span>
                          </button>
                          <button
                            onClick={() =>
                              handleShareTextViaWhatsApp(r.student, r.rank, r.obtained, r.total, r.pct, grade)
                            }
                            className="h-9 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-emerald text-xs font-semibold cursor-pointer whitespace-nowrap"
                          >
                            <MessageCircle className="w-3.5 h-3.5 shrink-0" />
                            <span>WA Text</span>
                          </button>
                          <button
                            onClick={() =>
                              setShareTarget({
                                student: r.student,
                                rank: r.rank,
                                pct: r.pct,
                                grade,
                                obtained: r.obtained,
                                total: r.total,
                                remark,
                              })
                            }
                            className="h-9 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap"
                          >
                            <Send className="w-3.5 h-3.5 shrink-0" />
                            <span>WA PDF</span>
                          </button>
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}

          {tab === 'analytics' && (
            <div className="space-y-6">
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <div className="rounded-2xl liquid-glass p-5">
                  <div className="text-xs text-slate-500 dark:text-slate-400">Highest / Lowest Score</div>
                  <div className="text-2xl font-bold text-blue-700 dark:text-blue-400 tabular-nums mt-1">
                    {gradedRanked.length ? `${Math.max(...gradedRanked.map((r) => r.pct)).toFixed(1)}%` : '0.0%'}
                  </div>
                  <div className="text-xs text-amber-600 dark:text-amber-400 font-semibold tabular-nums mt-0.5">
                    Low: {gradedRanked.length ? `${Math.min(...gradedRanked.map((r) => r.pct)).toFixed(1)}%` : '0.0%'}
                  </div>
                </div>
                <div className="rounded-2xl liquid-glass p-5">
                  <div className="text-xs text-slate-500 dark:text-slate-400">Class Average</div>
                  <div className="text-2xl font-bold text-violet-700 dark:text-violet-400 tabular-nums mt-1">
                    {gradedRanked.length ? `${classAvgPct.toFixed(1)}%` : '0.0%'}
                  </div>
                  <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums mt-0.5">
                    {gradedRanked.length} evaluated student{gradedRanked.length === 1 ? '' : 's'}
                  </div>
                </div>
                <div className="rounded-2xl liquid-glass p-5">
                  <div className="text-xs text-slate-500 dark:text-slate-400">Pass Rate ({passingPct}% min)</div>
                  <div className="text-2xl font-bold text-emerald-600 dark:text-emerald-400 tabular-nums mt-1">
                    {passRatePct.toFixed(1)}%
                  </div>
                  <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums mt-0.5">
                    {passCount} Pass · {failCount} Fail
                  </div>
                </div>
                <div className="rounded-2xl liquid-glass p-5">
                  <div className="text-xs text-slate-500 dark:text-slate-400">Class Progression Delta</div>
                  <div className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums mt-1">
                    {classTrend.length >= 2
                      ? `${classTrend[classTrend.length - 1].avgPct - classTrend[classTrend.length - 2].avgPct >= 0 ? '+' : ''}${(classTrend[classTrend.length - 1].avgPct - classTrend[classTrend.length - 2].avgPct).toFixed(1)}%`
                      : 'Baseline'}
                  </div>
                  <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums mt-0.5">
                    {classTrend.length} exam{classTrend.length === 1 ? '' : 's'} in {selectedExam.className}
                  </div>
                </div>
              </div>

              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="rounded-2xl liquid-glass p-5 space-y-4">
                  <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">Subject-Wise Average Performance</h3>
                  <div className="space-y-3">
                    {subjectAnalytics.map((s) => (
                      <div key={s.name} className="space-y-1">
                        <div className="flex justify-between text-xs tabular-nums">
                          <span className="text-slate-700 dark:text-slate-200">{s.name}</span>
                          <span className="font-mono font-semibold text-slate-900 dark:text-slate-100">{s.avg.toFixed(1)}%</span>
                        </div>
                        <div className="h-2.5 rounded-full bg-slate-200/80 dark:bg-slate-800 overflow-hidden">
                          {s.avg > 0 && (
                            <div
                              className="h-full bg-gradient-to-r from-blue-600 to-violet-600 rounded-full"
                              style={{ width: `${Math.min(100, s.avg)}%` }}
                            />
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>

                <div className="rounded-2xl liquid-glass p-5 space-y-4">
                  <div className="flex items-center justify-between gap-2">
                    <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                      Performance Over Time ({selectedExam.className})
                    </h3>
                    {classTrend.length === 1 && (
                      <span className="px-2 py-0.5 rounded-md bg-blue-600/15 text-[11px] font-semibold text-blue-700 dark:text-blue-300">
                        Single Exam Baseline
                      </span>
                    )}
                  </div>
                  <div className="flex items-end gap-4 h-36 pt-4">
                    {classTrend.map((pt, i) => (
                      <div key={i} className="flex-1 flex flex-col items-center gap-1 h-full justify-end">
                        <span className="text-xs font-mono font-semibold text-slate-800 dark:text-slate-200 tabular-nums">
                          {pt.avgPct.toFixed(0)}%
                        </span>
                        <div
                          className="w-full max-w-12 rounded-t-lg bg-gradient-to-t from-blue-700 to-violet-600"
                          style={{ height: pt.avgPct > 0 ? `${Math.max(8, pt.avgPct)}%` : '3px' }}
                        />
                        <span className="text-[11px] text-slate-500 dark:text-slate-400 truncate max-w-full">{pt.title}</span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>

              {gradedRanked.length > 0 && (
                <div className="rounded-2xl liquid-glass p-5 space-y-3">
                  <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                    Top Scores — {selectedExam.title}
                  </h3>
                  <div className="divide-y divide-slate-200/70 dark:divide-white/10">
                    {gradedRanked.slice(0, 5).map((r) => (
                      <div key={r.student.id} className="py-2.5 flex items-center justify-between gap-3 text-sm tabular-nums">
                        <div className="flex items-center gap-2.5 min-w-0">
                          <span className="px-2 py-0.5 rounded-md bg-blue-600/15 text-blue-700 dark:text-blue-300 text-xs font-bold shrink-0">
                            {ordinalRank(r.rank)}
                          </span>
                          <div className="min-w-0">
                            <div className="font-semibold text-slate-900 dark:text-slate-100 truncate">{r.student.fullName}</div>
                            <div className="text-xs text-slate-500 dark:text-slate-400">
                              Roll #{r.student.rollNumber} · {r.obtained} / {r.total}
                            </div>
                          </div>
                        </div>
                        <div className="flex items-center gap-2 shrink-0">
                          <span className="font-mono font-bold text-violet-700 dark:text-violet-300">
                            {r.pct.toFixed(1)}%
                          </span>
                          <span className="px-2 py-0.5 rounded-md liquid-btn-blue text-[11px] font-bold">
                            {gradeForPercentage(r.pct, gradeConfig)}
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}
        </>
      )}

      {createOpen && (
        <CreateExamModal
          defaultClass={students[0]?.className ?? 'Class 9'}
          classSubjects={classSubjects}
          onClose={() => setCreateOpen(false)}
          onCreate={onCreateExam}
        />
      )}

      {shareTarget && selectedExam && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
            <h3 className="text-lg font-bold">Share DMC PDF via WhatsApp</h3>
            <p className="text-sm text-slate-600 dark:text-slate-400">
              Generate the branded Detailed Marks Certificate (DMC) PDF for <strong>{shareTarget.student.fullName}</strong> (
              {shareTarget.obtained}/{shareTarget.total} · {shareTarget.pct.toFixed(1)}% · Grade {shareTarget.grade} · Rank{' '}
              {ordinalRank(shareTarget.rank)}) and open the share sheet / WhatsApp draft for{' '}
              <span className="font-mono">
                {shareTarget.student.parentContactNumber || shareTarget.student.contactNumber || 'parent contact'}
              </span>
              ?
            </p>
            <div className="flex justify-end gap-2">
              <button
                onClick={() => setShareTarget(null)}
                className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                Cancel
              </button>
              <button
                onClick={() =>
                  handleShareResultViaWhatsApp(shareTarget.student, shareTarget.rank, shareTarget.remark)
                }
                className="h-10 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                Generate PDF &amp; Share
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function CreateExamModal({
  defaultClass,
  classSubjects,
  onClose,
  onCreate,
}: {
  defaultClass: string;
  classSubjects: ClassSubjectTemplate[];
  onClose: () => void;
  onCreate: (
    title: string,
    examType: ExamType,
    examDate: string,
    className: string,
    section: string,
    studyGroup: string,
    isUpcoming: boolean,
    subjects: { subjectName: string; totalMarks: number }[]
  ) => Promise<void>;
}) {
  const [title, setTitle] = useState('');
  const [examType, setExamType] = useState<ExamType>('MONTHLY');
  const [className, setClassName] = useState(ALL_CLASSES.includes(defaultClass) ? defaultClass : 'Class 9');
  const [section, setSection] = useState('');
  const [studyGroup, setStudyGroup] = useState('Science');
  const [examDate, setExamDate] = useState(new Date().toISOString().slice(0, 10));
  const [subjectsText, setSubjectsText] = useState('English:75, Urdu:75, Mathematics:75, Physics:75, Chemistry:75');
  const [isUpcoming, setIsUpcoming] = useState(false);

  const classOptions = Array.from(new Set([...ALL_CLASSES, defaultClass].filter(Boolean)));
  const groupOptions = Array.from(new Set([...suggestedGroupsForClass(className), ...STUDY_GROUPS]));

  function loadClassSubjects(cls: string, grp: string) {
    const saved = classSubjects.filter(
      (t) => t.className === cls && t.studyGroup.toLowerCase() === grp.toLowerCase()
    );
    const items = saved.length
      ? saved.map((s) => `${s.subjectName}:${s.maxMarks}`)
      : defaultSubjectsFor(cls, grp).map((s) => `${s.subjectName}:${s.maxMarks}`);
    setSubjectsText(items.join(', '));
  }

  async function submit(e: FormEvent) {
    e.preventDefault();
    const parsed = subjectsText
      .split(',')
      .map((item) => {
        const [name, marks] = item.split(':');
        return {
          subjectName: (name ?? '').trim(),
          totalMarks: Number((marks ?? '100').trim()) || 100,
        };
      })
      .filter((s) => s.subjectName.length > 0);
    if (!title.trim() || !className.trim() || !parsed.length) return;
    await onCreate(
      title.trim(),
      examType,
      examDate,
      className.trim(),
      section.trim(),
      studyGroup.trim(),
      isUpcoming,
      parsed
    );
    onClose();
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-lg max-h-[90vh] overflow-y-auto rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-lg font-bold">Create Examination / Test</h3>
        <form onSubmit={submit} className="space-y-3">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium mb-1">Exam Title *</label>
              <input
                required
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Monthly Science Test"
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Exam Type</label>
              <select
                value={examType}
                onChange={(e) => setExamType(e.target.value as ExamType)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
              >
                {(Object.keys(EXAM_TYPE_LABELS) as ExamType[]).map((k) => (
                  <option key={k} value={k}>
                    {EXAM_TYPE_LABELS[k]}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <div>
              <label className="block text-xs font-medium mb-1">Class *</label>
              <select
                value={className}
                onChange={(e) => {
                  const next = e.target.value;
                  setClassName(next);
                  const sugg = suggestedGroupsForClass(next);
                  const grp = sugg.includes(studyGroup) ? studyGroup : sugg[0] ?? 'General';
                  setStudyGroup(grp);
                  loadClassSubjects(next, grp);
                }}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
              >
                {classOptions.map((c) => (
                  <option key={c} value={c}>
                    {c}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Study Group</label>
              <select
                value={studyGroup}
                onChange={(e) => {
                  setStudyGroup(e.target.value);
                  loadClassSubjects(className, e.target.value);
                }}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
              >
                {groupOptions.map((g) => (
                  <option key={g} value={g}>
                    {g}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium mb-1">Section (Optional)</label>
              <input
                value={section}
                onChange={(e) => setSection(e.target.value)}
                placeholder="e.g. A"
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium mb-1">Exam Date</label>
            <input
              type="date"
              value={examDate}
              onChange={(e) => setExamDate(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
            />
          </div>

          <div>
            <div className="flex items-center justify-between mb-1">
              <label className="block text-xs font-medium">Subjects (Name:TotalMarks, comma-separated)</label>
              <button
                type="button"
                onClick={() => loadClassSubjects(className, studyGroup)}
                className="text-xs font-semibold text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
              >
                Load Class Subjects
              </button>
            </div>
            <textarea
              required
              rows={2}
              value={subjectsText}
              onChange={(e) => setSubjectsText(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800 text-sm"
            />
          </div>

          <label className="flex items-center gap-2 text-xs">
            <input type="checkbox" checked={isUpcoming} onChange={(e) => setIsUpcoming(e.target.checked)} />
            Show in Dashboard Upcoming Tests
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
              Create
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
