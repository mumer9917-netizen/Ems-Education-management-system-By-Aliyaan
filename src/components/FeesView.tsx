import { FormEvent, useMemo, useState } from 'react';
import { FileDown, MessageCircle, RotateCcw, Search, Wallet } from 'lucide-react';
import { AcademySettings, FeePayment, Student } from '../types/academy';
import { Translations } from '../i18n/translations';
import { downloadFeeReceiptPdf } from '../utils/pdfReports';

interface FeesViewProps {
  settings: AcademySettings;
  students: Student[];
  fees: FeePayment[];
  t: Translations;
  onRecordPayment: (
    student: Student,
    month: string,
    amount: number,
    paymentDate: string,
    notes: string
  ) => Promise<FeePayment>;
}

export function FeesView({ settings, students, fees, t, onRecordPayment }: FeesViewProps) {
  const [tab, setTab] = useState<'collect' | 'pending' | 'history'>('collect');
  const [month, setMonth] = useState(new Date().toISOString().slice(0, 7));
  const [query, setQuery] = useState('');
  const [payingStudent, setPayingStudent] = useState<Student | null>(null);
  const [whatsAppConfirm, setWhatsAppConfirm] = useState<{ student: Student; pending: number } | null>(null);

  const activeStudents = useMemo(() => {
    const q = query.trim().toLowerCase();
    return students.filter(
      (s) =>
        s.isActive &&
        (!q || s.fullName.toLowerCase().includes(q) || s.rollNumber.toLowerCase().includes(q) || s.studentCode.toLowerCase().includes(q))
    );
  }, [students, query]);

  const pendingList = useMemo(() => {
    return activeStudents
      .map((s) => {
        const paid = fees.find((f) => f.studentId === s.id && f.feeMonth === month)?.amountPaid ?? 0;
        const pending = Math.max(0, s.monthlyFee - paid);
        return { student: s, paid, pending };
      })
      .filter((x) => x.pending > 0);
  }, [activeStudents, fees, month]);

  const monthCollection = useMemo(
    () => fees.filter((f) => f.feeMonth === month).reduce((a, b) => a + b.amountPaid, 0),
    [fees, month]
  );

  function openWhatsAppConfirmed(student: Student, pending: number) {
    const rawPhone = (student.parentContactNumber || student.contactNumber).replace(/[^0-9]/g, '');
    const msg = encodeURIComponent(
      `Assalam-o-Alaikum,\n*${settings.academyName}*\nFee Reminder / فیس یاددہانی\nStudent: ${student.fullName} (${student.className})\nMonth: ${month}\nPending Fee: ${settings.currency} ${pending.toLocaleString()}\nبراہ کرم واجب الادا فیس جلد جمع کروائیں۔ شکریہ!\nPlease submit the fee at your earliest convenience. Thank you.`
    );
    const url = rawPhone ? `https://wa.me/${rawPhone}?text=${msg}` : `https://wa.me/?text=${msg}`;
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.target = '_blank';
    anchor.rel = 'noopener noreferrer';
    anchor.click();
    setWhatsAppConfirm(null);
  }

  function openWhatsAppReceipt(student: Student, payment: FeePayment) {
    const rawPhone = (student.parentContactNumber || student.contactNumber).replace(/[^0-9]/g, '');
    const msg = encodeURIComponent(
      `Assalam-o-Alaikum,\n*${settings.academyName}*\nOfficial Fee Receipt / فیس رسید\nReceipt #: ${payment.receiptNumber}\nStudent: ${student.fullName} (${student.className})\nMonth: ${payment.feeMonth} | Date: ${payment.paymentDate}\nPaid Amount: ${settings.currency} ${payment.amountPaid.toLocaleString()}\nRemaining Balance: ${settings.currency} ${payment.remainingBalance.toLocaleString()}\nفیس موصول ہو گئی ہے۔ آپ کے تعاون کا شکریہ!`
    );
    const url = rawPhone ? `https://wa.me/${rawPhone}?text=${msg}` : `https://wa.me/?text=${msg}`;
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.target = '_blank';
    anchor.rel = 'noopener noreferrer';
    anchor.click();
  }

  const currentMonthDefault = new Date().toISOString().slice(0, 7);

  return (
    <div className="space-y-5">
      <div className="liquid-tab-bar">
        {(['collect', 'pending', 'history'] as const).map((k) => (
          <button
            key={k}
            onClick={() => setTab(k)}
            className={`h-9 px-4 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
              tab === k
                ? 'liquid-pill-active'
                : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
            }`}
          >
            {k === 'collect' ? 'Monthly Collection' : k === 'pending' ? `Pending (${pendingList.length})` : 'Payment History'}
          </button>
        ))}
      </div>

      <div className="rounded-2xl liquid-glass p-5 space-y-3.5">
        <div className="grid grid-cols-1 md:grid-cols-12 gap-3.5 items-end">
          <div className="md:col-span-4">
            <label className="block text-xs font-semibold text-slate-600 dark:text-slate-300 mb-1.5">
              Fee Month (YYYY-MM)
            </label>
            <input
              type="month"
              value={month}
              onChange={(e) => setMonth(e.target.value)}
              className="w-full h-10 px-3.5 rounded-xl liquid-input text-sm font-mono tabular-nums"
            />
          </div>
          <div className="md:col-span-6">
            <label className="block text-xs font-semibold text-slate-600 dark:text-slate-300 mb-1.5">
              Search Student / Roll # / Receipt
            </label>
            <div className="relative">
              <Search className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search by name, roll #, student ID, or receipt #..."
                className="w-full h-10 ps-10 pe-3.5 rounded-xl liquid-input text-sm"
              />
            </div>
          </div>
          <div className="md:col-span-2 flex gap-2">
            <button
              type="button"
              onClick={() => {
                setQuery('');
                setMonth(currentMonthDefault);
              }}
              className="w-full h-10 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap"
            >
              <RotateCcw className="w-3.5 h-3.5 shrink-0" />
              <span>This Month</span>
            </button>
          </div>
        </div>

        <div className="text-xs text-slate-600 dark:text-slate-300 tabular-nums flex flex-wrap items-center gap-3 pt-1 border-t border-slate-200/60 dark:border-white/10">
          <span className="font-semibold">Month: {month}</span>
          <span aria-hidden="true">·</span>
          <span className="text-emerald-700 dark:text-emerald-400 font-semibold">
            Collected: {settings.currency} {monthCollection.toLocaleString()}
          </span>
          <span aria-hidden="true">·</span>
          <span className="text-red-600 dark:text-red-400 font-semibold">
            Outstanding: {settings.currency} {pendingList.reduce((a, b) => a + b.pending, 0).toLocaleString()}
          </span>
        </div>
      </div>

      {tab === 'collect' && (
        <div className="rounded-2xl liquid-glass divide-y divide-slate-100/80 dark:divide-slate-800/80">
          {activeStudents.length === 0 ? (
            <div className="p-8 text-center text-sm text-slate-500">{t.common.noData}</div>
          ) : (
            activeStudents.map((s) => {
              const payment = fees.find((f) => f.studentId === s.id && f.feeMonth === month);
              const paid = payment?.amountPaid ?? 0;
              const bal = Math.max(0, s.monthlyFee - paid);
              return (
                <div key={s.id} className="px-4 py-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div>
                    <div className="text-sm font-semibold text-slate-900 dark:text-slate-100">{s.fullName}</div>
                    <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                      {s.className} · Roll #{s.rollNumber} · Monthly Fee: {settings.currency} {s.monthlyFee.toLocaleString()}
                    </div>
                  </div>
                  <div className="flex flex-wrap items-center gap-2 tabular-nums">
                    <div className="text-xs text-end me-1">
                      <div className="text-emerald-600 dark:text-emerald-400 font-medium">
                        {t.common.paid}: {settings.currency} {paid.toLocaleString()}
                      </div>
                      <div className={bal > 0 ? 'text-red-600 dark:text-red-400 font-semibold' : 'text-slate-500'}>
                        {t.common.balance}: {settings.currency} {bal.toLocaleString()}
                      </div>
                    </div>
                    {payment && (
                      <>
                        <button
                          onClick={() => downloadFeeReceiptPdf(settings, s, payment)}
                          className="h-9 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
                        >
                          <FileDown className="w-3.5 h-3.5 shrink-0" />
                          <span>Receipt PDF</span>
                        </button>
                        <button
                          onClick={() => openWhatsAppReceipt(s, payment)}
                          className="h-9 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-emerald text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
                        >
                          <MessageCircle className="w-3.5 h-3.5 shrink-0" />
                          <span>WA Receipt</span>
                        </button>
                      </>
                    )}
                    <button
                      onClick={() => setPayingStudent(s)}
                      className="h-9 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
                    >
                      <Wallet className="w-3.5 h-3.5 text-white shrink-0" />
                      <span>{bal > 0 ? 'Record Payment' : 'Add Payment'}</span>
                    </button>
                  </div>
                </div>
              );
            })
          )}
        </div>
      )}

      {tab === 'pending' && (
        <div className="rounded-2xl liquid-glass divide-y divide-slate-100/80 dark:divide-slate-800/80">
          {pendingList.length === 0 ? (
            <div className="p-8 text-center text-sm text-slate-500">All active students are cleared for {month}.</div>
          ) : (
            pendingList.map(({ student, paid, pending }) => (
              <div key={student.id} className="px-4 py-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <div>
                  <div className="text-sm font-semibold text-slate-900 dark:text-slate-100">{student.fullName}</div>
                  <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                    {student.className} · Parent: {student.parentContactNumber || student.contactNumber || 'Not set'} · Paid {settings.currency} {paid.toLocaleString()}
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-sm font-mono font-bold text-red-600 dark:text-red-400 tabular-nums">
                    {settings.currency} {pending.toLocaleString()}
                  </span>
                  <button
                    onClick={() => setWhatsAppConfirm({ student, pending })}
                    className="h-9 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl liquid-btn-emerald text-xs font-semibold cursor-pointer whitespace-nowrap shrink-0"
                  >
                    <MessageCircle className="w-3.5 h-3.5 shrink-0" />
                    <span>{t.actions.sendWhatsApp}</span>
                  </button>
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {tab === 'history' && (() => {
        const q = query.trim().toLowerCase();
        const filteredHistory = [...fees]
          .filter((f) => {
            if (!q) return true;
            const st = students.find((s) => s.id === f.studentId);
            return (
              st?.fullName.toLowerCase().includes(q) ||
              st?.rollNumber.toLowerCase().includes(q) ||
              st?.studentCode.toLowerCase().includes(q) ||
              f.receiptNumber.toLowerCase().includes(q)
            );
          })
          .sort((a, b) => b.paymentDate.localeCompare(a.paymentDate));
        return (
          <div className="rounded-2xl liquid-glass divide-y divide-slate-100/80 dark:divide-slate-800/80">
            {filteredHistory.length === 0 ? (
              <div className="p-8 text-center text-sm text-slate-500">{t.common.noData}</div>
            ) : (
              filteredHistory.map((f) => {
                const st = students.find((s) => s.id === f.studentId);
                return (
                  <div key={f.id} className="px-4 py-3 flex items-center justify-between gap-3 text-sm">
                    <div>
                      <div className="font-semibold text-slate-900 dark:text-slate-100">
                        {st?.fullName ?? `Student #${f.studentId}`} · #{f.receiptNumber}
                      </div>
                      <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                        Month: {f.feeMonth} · Paid Date: {f.paymentDate} · Balance: {settings.currency} {f.remainingBalance.toLocaleString()}
                      </div>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="font-mono font-semibold tabular-nums me-1">
                        {settings.currency} {f.amountPaid.toLocaleString()}
                      </span>
                      {st && (
                        <>
                          <button
                            onClick={() => downloadFeeReceiptPdf(settings, st, f)}
                            className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer"
                            title="Download Receipt PDF"
                          >
                            <FileDown className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => openWhatsAppReceipt(st, f)}
                            className="h-9 w-9 inline-flex items-center justify-center rounded-xl liquid-btn-emerald cursor-pointer"
                            title="Send WhatsApp Receipt"
                          >
                            <MessageCircle className="w-4 h-4" />
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                );
              })
            )}
          </div>
        );
      })()}

      {payingStudent && (
        <FeePaymentModal
          student={payingStudent}
          month={month}
          existingPaid={fees.find((f) => f.studentId === payingStudent.id && f.feeMonth === month)?.amountPaid ?? 0}
          settings={settings}
          onClose={() => setPayingStudent(null)}
          onSubmit={async (amount, paymentDate, notes, downloadPdf) => {
            const saved = await onRecordPayment(payingStudent, month, amount, paymentDate, notes);
            if (downloadPdf) {
              await downloadFeeReceiptPdf(settings, payingStudent, saved);
            }
            setPayingStudent(null);
          }}
        />
      )}

      {whatsAppConfirm && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
            <h3 className="text-lg font-bold">Confirm WhatsApp Fee Reminder</h3>
            <p className="text-sm text-slate-600 dark:text-slate-300">
              Open WhatsApp to send a pending fee reminder of{' '}
              <strong>{settings.currency} {whatsAppConfirm.pending.toLocaleString()}</strong> for{' '}
              <strong>{whatsAppConfirm.student.fullName}</strong> ({month}) to{' '}
              <span className="font-mono">{whatsAppConfirm.student.parentContactNumber || whatsAppConfirm.student.contactNumber || 'selected contact'}</span>?
            </p>
            <div className="flex justify-end gap-2">
              <button
                onClick={() => setWhatsAppConfirm(null)}
                className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                {t.actions.cancel}
              </button>
              <button
                onClick={() => openWhatsAppConfirmed(whatsAppConfirm.student, whatsAppConfirm.pending)}
                className="h-10 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                Confirm &amp; Open WhatsApp
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function FeePaymentModal({
  student,
  month,
  existingPaid,
  settings,
  onClose,
  onSubmit,
}: {
  student: Student;
  month: string;
  existingPaid: number;
  settings: AcademySettings;
  onClose: () => void;
  onSubmit: (amount: number, paymentDate: string, notes: string, downloadPdf: boolean) => Promise<void>;
}) {
  const remaining = Math.max(0, student.monthlyFee - existingPaid);
  const [amount, setAmount] = useState(String(remaining > 0 ? remaining : student.monthlyFee));
  const [paymentDate, setPaymentDate] = useState(new Date().toISOString().slice(0, 10));
  const [notes, setNotes] = useState('');
  const [downloadPdf, setDownloadPdf] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    const val = Number(amount);
    if (Number.isNaN(val) || val <= 0) {
      setErr('Enter a valid payment amount greater than 0.');
      return;
    }
    await onSubmit(val, paymentDate, notes, downloadPdf);
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-lg font-bold">Record Fee Payment</h3>
        <div className="text-xs text-slate-600 dark:text-slate-300 space-y-0.5 tabular-nums">
          <div>{student.fullName} ({student.className}) · Month: {month}</div>
          <div>Total Fee: {settings.currency} {student.monthlyFee.toLocaleString()} · Already Paid: {settings.currency} {existingPaid.toLocaleString()}</div>
          <div className="font-semibold text-blue-700 dark:text-blue-400">Remaining Balance: {settings.currency} {remaining.toLocaleString()}</div>
        </div>
        <form onSubmit={handleSubmit} className="space-y-3">
          <div>
            <label className="block text-xs font-medium mb-1">Amount Paying Now ({settings.currency})</label>
            <input
              type="number"
              required
              min={1}
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Payment Date</label>
            <input
              type="date"
              required
              value={paymentDate}
              onChange={(e) => setPaymentDate(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Notes</label>
            <input
              type="text"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder="Optional note or installment remark"
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm"
            />
          </div>
          <label className="flex items-center gap-2 text-xs text-slate-700 dark:text-slate-300">
            <input type="checkbox" checked={downloadPdf} onChange={(e) => setDownloadPdf(e.target.checked)} />
            Automatically download branded PDF Fee Receipt
          </label>
          {err && <p className="text-xs text-red-600">{err}</p>}
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={onClose} className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer">
              Cancel
            </button>
            <button type="submit" className="h-10 px-4 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer">
              Save Payment
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
