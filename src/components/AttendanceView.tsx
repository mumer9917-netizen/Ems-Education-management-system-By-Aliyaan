import { useMemo, useState } from 'react';
import { MessageCircle } from 'lucide-react';
import { AttendanceRecord, AttendanceStatus, Student } from '../types/academy';
import { Translations } from '../i18n/translations';

interface AttendanceViewProps {
  students: Student[];
  attendance: AttendanceRecord[];
  t: Translations;
  onMarkAttendance: (studentId: number, date: string, status: AttendanceStatus) => Promise<void>;
  onBulkMark: (className: string, date: string, status: AttendanceStatus) => Promise<void>;
}

export function AttendanceView({
  students,
  attendance,
  t,
  onMarkAttendance,
  onBulkMark,
}: AttendanceViewProps) {
  const [tab, setTab] = useState<'daily' | 'calendar'>('daily');
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().slice(0, 10));
  const [selectedMonth, setSelectedMonth] = useState(new Date().toISOString().slice(0, 7));
  const [classFilter, setClassFilter] = useState('ALL');

  const activeStudents = useMemo(() => students.filter((s) => s.isActive), [students]);
  const classes = useMemo(
    () => Array.from(new Set(activeStudents.map((s) => s.className))).sort(),
    [activeStudents]
  );

  const visibleStudents = useMemo(
    () => activeStudents.filter((s) => classFilter === 'ALL' || s.className === classFilter),
    [activeStudents, classFilter]
  );

  const dayMap = useMemo(() => {
    const map = new Map<number, AttendanceStatus>();
    attendance.filter((a) => a.date === selectedDate).forEach((a) => map.set(a.studentId, a.status));
    return map;
  }, [attendance, selectedDate]);

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="liquid-tab-bar">
          <button
            onClick={() => setTab('daily')}
            className={`h-9 px-4 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
              tab === 'daily'
                ? 'liquid-pill-active'
                : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
            }`}
          >
            Daily Register
          </button>
          <button
            onClick={() => setTab('calendar')}
            className={`h-9 px-4 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
              tab === 'calendar'
                ? 'liquid-pill-active'
                : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
            }`}
          >
            Monthly Calendar &amp; Summary
          </button>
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

          {tab === 'daily' ? (
            <>
              <input
                type="date"
                value={selectedDate}
                onChange={(e) => setSelectedDate(e.target.value)}
                className="h-10 px-3.5 rounded-xl liquid-input text-sm font-mono tabular-nums"
              />
              <button
                onClick={() => onBulkMark(classFilter, selectedDate, 'PRESENT')}
                className="h-10 px-4 rounded-xl liquid-btn-blue text-xs font-semibold inline-flex items-center justify-center cursor-pointer whitespace-nowrap shrink-0"
              >
                Mark All Present
              </button>
            </>
          ) : (
            <input
              type="month"
              value={selectedMonth}
              onChange={(e) => setSelectedMonth(e.target.value)}
              className="h-10 px-3.5 rounded-xl liquid-input text-sm font-mono tabular-nums"
            />
          )}
        </div>
      </div>

      {tab === 'daily' ? (
        <div className="rounded-2xl liquid-glass overflow-hidden">
          {visibleStudents.length === 0 ? (
            <div className="p-8 text-center text-sm text-slate-500">{t.common.noData}</div>
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {visibleStudents.map((s) => {
                const status = dayMap.get(s.id);
                return (
                  <div key={s.id} className="px-4 py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                    <div>
                      <div className="text-sm font-semibold text-slate-900 dark:text-slate-100">{s.fullName}</div>
                      <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                        {s.className} · Roll #{s.rollNumber} · {s.studentCode}
                      </div>
                    </div>
                    <div className="flex flex-wrap items-center gap-2">
                      {(['PRESENT', 'ABSENT', 'LEAVE'] as AttendanceStatus[]).map((opt) => {
                        const active = status === opt;
                        const activeClass =
                          opt === 'PRESENT'
                            ? 'bg-emerald-600 text-white'
                            : opt === 'ABSENT'
                              ? 'bg-red-600 text-white'
                              : 'bg-amber-600 text-white';
                        return (
                          <button
                            key={opt}
                            onClick={() => onMarkAttendance(s.id, selectedDate, opt)}
                            className={`h-9 min-w-[76px] px-3.5 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap shrink-0 active:scale-[0.97] ${
                              active
                                ? activeClass
                                : 'liquid-btn-outline'
                            }`}
                          >
                            {opt === 'PRESENT' ? t.common.present : opt === 'ABSENT' ? t.common.absent : t.common.leave}
                          </button>
                        );
                      })}
                      {status === 'ABSENT' && (
                        <button
                          type="button"
                          onClick={() => {
                            const rawPhone = (s.parentContactNumber || s.contactNumber).replace(/[^0-9]/g, '');
                            const msg = encodeURIComponent(
                              `Assalam-o-Alaikum,\nAttendance Alert / حاضری کی اطلاع\nYour child ${s.fullName} (${s.className} · Roll #${s.rollNumber}) was marked ABSENT on ${selectedDate}.\nآپ کا بچہ آج (${selectedDate}) اکیڈمی سے غیر حاضر تھا۔ براہ کرم خیریت سے مطلع فرمائیں۔`
                            );
                            const url = rawPhone ? `https://wa.me/${rawPhone}?text=${msg}` : `https://wa.me/?text=${msg}`;
                            const anchor = document.createElement('a');
                            anchor.href = url;
                            anchor.target = '_blank';
                            anchor.rel = 'noopener noreferrer';
                            anchor.click();
                          }}
                          title="Send WhatsApp Absence Alert"
                          className="h-9 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-emerald text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
                        >
                          <MessageCircle className="w-3.5 h-3.5 shrink-0" />
                          <span>Alert</span>
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      ) : (
        <div className="space-y-6">
          <div className="rounded-2xl liquid-glass p-5 space-y-4">
            <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">
              Monthly Attendance Calendar ({selectedMonth})
            </h3>
            <div className="grid grid-cols-7 gap-2">
              {Array.from({ length: 31 }, (_, i) => i + 1).map((day) => {
                const dateStr = `${selectedMonth}-${String(day).padStart(2, '0')}`;
                const recs = attendance.filter((a) => a.date === dateStr);
                const pres = recs.filter((a) => a.status === 'PRESENT').length;
                const tone =
                  recs.length === 0
                    ? 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-400'
                    : pres >= recs.length / 2
                      ? 'bg-emerald-100 dark:bg-emerald-950/60 text-emerald-800 dark:text-emerald-300'
                      : 'bg-red-100 dark:bg-red-950/60 text-red-800 dark:text-red-300';
                return (
                  <button
                    key={day}
                    onClick={() => {
                      setSelectedDate(dateStr);
                      setTab('daily');
                    }}
                    className={`p-2 rounded-xl text-center transition-colors cursor-pointer ${tone}`}
                  >
                    <div className="text-xs font-bold tabular-nums">{day}</div>
                    <div className="text-[10px] tabular-nums">{recs.length ? `${pres}/${recs.length}` : '—'}</div>
                  </button>
                );
              })}
            </div>
          </div>

          <div className="rounded-2xl liquid-glass overflow-hidden">
            <div className="px-4 py-3 border-b border-slate-200/80 dark:border-slate-800 text-sm font-semibold">
              Student Attendance Percentage ({selectedMonth})
            </div>
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {visibleStudents.map((s) => {
                const recs = attendance.filter((a) => a.studentId === s.id && a.date.startsWith(selectedMonth));
                const pres = recs.filter((a) => a.status === 'PRESENT').length;
                const pct = recs.length ? ((pres / recs.length) * 100).toFixed(1) : '0.0';
                return (
                  <div key={s.id} className="px-4 py-3 flex items-center justify-between text-sm tabular-nums">
                    <span>{s.fullName} ({s.className})</span>
                    <span className="font-mono font-semibold text-blue-700 dark:text-blue-400">
                      {pres} / {recs.length} · {pct}%
                    </span>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
