import { FormEvent, useMemo, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import {
  BarChart3,
  CalendarCheck2,
  Eye,
  MessageCircle,
  Pencil,
  Phone,
  Plus,
  Search,
  Trash2,
  UserCheck,
  Users,
  Wallet,
  X,
} from 'lucide-react';
import { AttendanceStatus, StaffAttendanceRecord, StaffMember } from '../types/academy';

interface StaffScreenProps {
  academyId: number;
  currency: string;
  isDarkMode: boolean;
  staffMembers: StaffMember[];
  staffAttendance: StaffAttendanceRecord[];
  onSaveStaff: (
    data: Omit<StaffMember, 'id' | 'createdAt'>,
    existingId?: number
  ) => Promise<string | null>;
  onDeleteStaff: (id: number) => Promise<void>;
  onMarkStaffAttendance: (
    staffId: number,
    date: string,
    status: AttendanceStatus,
    remarks: string
  ) => Promise<void>;
}

const QUALIFICATION_PRESETS = ['M.Phil', 'MSc', 'BS', 'DVM', 'B.Ed', 'MA'];
const DESIGNATION_PRESETS = [
  'Principal',
  'Senior Subject Specialist',
  'Lecturer',
  'Teacher',
  'Coordinator',
  'Admin Staff',
];
const SALARY_TYPE_PRESETS = ['Fixed Monthly', 'Per Lecture', 'Percentage Share'];
const STATUS_FILTERS: Array<'All' | 'Active' | 'On Leave' | 'Inactive'> = [
  'All',
  'Active',
  'On Leave',
  'Inactive',
];
const DEPARTMENT_COLORS = ['#2563EB', '#7C3AED', '#0D9488', '#D97706', '#DB2777', '#0284C7'];

interface DepartmentPayrollDatum {
  department: string;
  totalPayroll: number;
  staffCount: number;
  color: string;
}

export function StaffScreen({
  academyId,
  currency,
  isDarkMode,
  staffMembers,
  staffAttendance,
  onSaveStaff,
  onDeleteStaff,
  onMarkStaffAttendance,
}: StaffScreenProps) {
  const [query, setQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState<'All' | 'Active' | 'On Leave' | 'Inactive'>('All');
  const [formOpen, setFormOpen] = useState(false);
  const [editingStaff, setEditingStaff] = useState<StaffMember | null>(null);
  const [viewingStaff, setViewingStaff] = useState<StaffMember | null>(null);
  const [deletingStaff, setDeletingStaff] = useState<StaffMember | null>(null);
  const [attendanceTarget, setAttendanceTarget] = useState<StaffMember | null>(null);

  const todayDate = useMemo(() => new Date().toISOString().slice(0, 10), []);

  const todayAttendanceByStaffId = useMemo(() => {
    const map = new Map<number, StaffAttendanceRecord>();
    staffAttendance
      .filter((a) => a.date === todayDate)
      .forEach((a) => map.set(a.staffId, a));
    return map;
  }, [staffAttendance, todayDate]);

  const activeStaffCount = useMemo(
    () => staffMembers.filter((s) => s.status === 'Active').length,
    [staffMembers]
  );

  const totalMonthlyPayroll = useMemo(
    () =>
      staffMembers
        .filter((s) => s.status !== 'Inactive')
        .reduce((sum, s) => sum + (Number(s.monthlySalary) || 0), 0),
    [staffMembers]
  );

  const payrollByDepartment = useMemo<DepartmentPayrollDatum[]>(() => {
    const grouped = new Map<string, { totalPayroll: number; staffCount: number }>();
    staffMembers
      .filter((s) => s.status !== 'Inactive')
      .forEach((s) => {
        const dept =
          s.designation.trim() ||
          s.specialization.trim() ||
          'General';
        const prev = grouped.get(dept) ?? { totalPayroll: 0, staffCount: 0 };
        grouped.set(dept, {
          totalPayroll: prev.totalPayroll + (Number(s.monthlySalary) || 0),
          staffCount: prev.staffCount + 1,
        });
      });

    return Array.from(grouped.entries())
      .map(([department, info], idx) => ({
        department,
        totalPayroll: info.totalPayroll,
        staffCount: info.staffCount,
        color: DEPARTMENT_COLORS[idx % DEPARTMENT_COLORS.length],
      }))
      .sort((a, b) => b.totalPayroll - a.totalPayroll);
  }, [staffMembers]);

  const filteredStaff = useMemo(() => {
    const q = query.trim().toLowerCase();
    return staffMembers
      .filter((s) => {
        const matchesStatus = statusFilter === 'All' || s.status === statusFilter;
        const matchesQuery =
          !q ||
          s.name.toLowerCase().includes(q) ||
          s.designation.toLowerCase().includes(q) ||
          s.specialization.toLowerCase().includes(q) ||
          s.qualification.toLowerCase().includes(q) ||
          s.assignedSubjects.toLowerCase().includes(q) ||
          s.assignedClasses.toLowerCase().includes(q) ||
          s.cnic.toLowerCase().includes(q) ||
          s.phoneNumber.toLowerCase().includes(q);
        return matchesStatus && matchesQuery;
      })
      .sort((a, b) => a.name.localeCompare(b.name));
  }, [staffMembers, query, statusFilter]);

  function openWhatsApp(rawPhone: string, staffName: string) {
    const digits = rawPhone.replace(/[^\d]/g, '');
    if (!digits) return;
    const text = encodeURIComponent(`Assalam-o-Alaikum ${staffName}, `);
    window.open(`https://wa.me/${digits}?text=${text}`, '_blank', 'noopener,noreferrer');
  }

  return (
    <div className="space-y-5">
      {/* KPI Summary Strip */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="rounded-2xl liquid-glass p-5 flex items-center justify-between gap-3">
          <div>
            <div className="text-[13px] font-medium text-slate-600 dark:text-slate-400">Total Staff</div>
            <div className="text-2xl sm:text-[26px] font-bold tracking-tight text-slate-900 dark:text-white tabular-nums mt-1">
              {staffMembers.length}
            </div>
          </div>
          <div className="w-10 h-10 rounded-xl bg-blue-600/12 text-blue-700 dark:text-blue-300 flex items-center justify-center shrink-0">
            <Users className="w-5 h-5" />
          </div>
        </div>

        <div className="rounded-2xl liquid-glass p-5 flex items-center justify-between gap-3">
          <div>
            <div className="text-[13px] font-medium text-slate-600 dark:text-slate-400">Active Teachers &amp; Staff</div>
            <div className="text-2xl sm:text-[26px] font-bold tracking-tight text-emerald-600 dark:text-emerald-400 tabular-nums mt-1">
              {activeStaffCount}
            </div>
          </div>
          <div className="w-10 h-10 rounded-xl bg-emerald-600/12 text-emerald-700 dark:text-emerald-400 flex items-center justify-center shrink-0">
            <UserCheck className="w-5 h-5" />
          </div>
        </div>

        <div className="rounded-2xl liquid-glass p-5 flex items-center justify-between gap-3">
          <div>
            <div className="text-[13px] font-medium text-slate-600 dark:text-slate-400">Monthly Payroll</div>
            <div className="text-2xl sm:text-[26px] font-bold tracking-tight text-slate-900 dark:text-white tabular-nums mt-1">
              {currency} {totalMonthlyPayroll.toLocaleString()}
            </div>
          </div>
          <div className="w-10 h-10 rounded-xl bg-indigo-600/12 text-indigo-700 dark:text-cyan-300 flex items-center justify-center shrink-0">
            <Wallet className="w-5 h-5" />
          </div>
        </div>
      </div>

      {/* Department Monthly Payroll Distribution Summary Card (Recharts) */}
      <div className="rounded-2xl liquid-glass p-5 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-blue-600/12 text-blue-700 dark:text-blue-300 flex items-center justify-center shrink-0">
              <BarChart3 className="w-4 h-4" />
            </div>
            <div>
              <h2 className="text-sm font-bold text-slate-900 dark:text-slate-100">
                Monthly Payroll Distribution by Department
              </h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                Active and on-leave staff salary allocation grouped by department / designation
              </p>
            </div>
          </div>
          <div className="text-xs font-semibold text-slate-700 dark:text-slate-300 tabular-nums">
            {payrollByDepartment.length} {payrollByDepartment.length === 1 ? 'Department' : 'Departments'} · {currency}{' '}
            {totalMonthlyPayroll.toLocaleString()}
          </div>
        </div>

        {payrollByDepartment.length === 0 ? (
          <div className="py-8 text-center text-sm text-slate-500 dark:text-slate-400">
            Add staff members with monthly salary data to view department payroll distribution.
          </div>
        ) : (
          <>
            <div className="h-64 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={payrollByDepartment}
                  margin={{ top: 10, right: 16, left: 8, bottom: 8 }}
                >
                  <CartesianGrid
                    strokeDasharray="3 3"
                    stroke={isDarkMode ? 'rgba(148,163,184,0.16)' : 'rgba(148,163,184,0.35)'}
                    vertical={false}
                  />
                  <XAxis
                    dataKey="department"
                    tick={{
                      fill: isDarkMode ? '#cbd5e1' : '#334155',
                      fontSize: 12,
                    }}
                    axisLine={{ stroke: isDarkMode ? 'rgba(148,163,184,0.25)' : 'rgba(148,163,184,0.45)' }}
                    tickLine={false}
                  />
                  <YAxis
                    tickFormatter={(value: number) => `${value >= 1000 ? `${Math.round(value / 1000)}k` : value}`}
                    tick={{
                      fill: isDarkMode ? '#94a3b8' : '#475569',
                      fontSize: 11,
                    }}
                    axisLine={false}
                    tickLine={false}
                  />
                  <Tooltip
                    cursor={{ fill: isDarkMode ? 'rgba(255,255,255,0.04)' : 'rgba(37,99,235,0.06)' }}
                    contentStyle={{
                      backgroundColor: isDarkMode ? '#0f172a' : '#ffffff',
                      borderColor: isDarkMode ? 'rgba(255,255,255,0.15)' : 'rgba(203,213,225,0.8)',
                      borderRadius: '0.75rem',
                      color: isDarkMode ? '#f8fafc' : '#0f172a',
                      fontSize: '12px',
                    }}
                    formatter={(value, _name, props) => {
                      const numeric = Number(value ?? 0);
                      const count = (props?.payload as DepartmentPayrollDatum | undefined)?.staffCount ?? 0;
                      return [`${currency} ${numeric.toLocaleString()} (${count} staff)`, 'Monthly Payroll'];
                    }}
                  />
                  <Bar dataKey="totalPayroll" radius={[8, 8, 0, 0]} maxBarSize={56}>
                    {payrollByDepartment.map((entry) => (
                      <Cell key={entry.department} fill={entry.color} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>

            <div className="pt-2 border-t border-slate-200/70 dark:border-slate-800 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-x-6 gap-y-1.5 text-xs">
              {payrollByDepartment.map((bucket) => (
                <div key={bucket.department} className="flex items-center justify-between gap-2 py-1">
                  <span className="truncate font-medium text-slate-700 dark:text-slate-300">
                    {bucket.department} ({bucket.staffCount})
                  </span>
                  <span className="font-mono tabular-nums font-semibold text-slate-900 dark:text-slate-100 shrink-0">
                    {currency} {bucket.totalPayroll.toLocaleString()}
                  </span>
                </div>
              ))}
            </div>
          </>
        )}
      </div>

      {/* Search, Filter & Add Staff Toolbar */}
      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-3">
        <div className="relative flex-1 max-w-xl">
          <Search className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search staff by name, subject, designation, CNIC, or phone..."
            className="w-full h-11 sm:h-10 ps-10 pe-4 rounded-xl liquid-input text-sm"
          />
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <div className="liquid-tab-bar">
            {STATUS_FILTERS.map((status) => (
              <button
                key={status}
                onClick={() => setStatusFilter(status)}
                className={`h-9 px-3.5 rounded-xl text-xs font-semibold transition-all cursor-pointer whitespace-nowrap ${
                  statusFilter === status
                    ? 'liquid-pill-active'
                    : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                {status}
              </button>
            ))}
          </div>

          <button
            onClick={() => {
              setEditingStaff(null);
              setFormOpen(true);
            }}
            className="h-10 inline-flex items-center justify-center gap-2 px-4 rounded-xl liquid-btn-blue text-sm font-semibold transition-all whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Plus className="w-4 h-4 shrink-0" />
            <span>Add Staff</span>
          </button>
        </div>
      </div>

      {/* Staff Biodata Cards */}
      {filteredStaff.length === 0 ? (
        <div className="rounded-2xl liquid-glass p-10 text-center space-y-3">
          <p className="text-sm text-slate-500 dark:text-slate-400">
            {staffMembers.length === 0
              ? 'No teachers or staff members added yet.'
              : 'No staff records match your current search or filter.'}
          </p>
          <button
            onClick={() => {
              setEditingStaff(null);
              setFormOpen(true);
            }}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer"
          >
            <Plus className="w-3.5 h-3.5" />
            <span>Add Staff Member</span>
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {filteredStaff.map((staff) => {
            const todayRecord = todayAttendanceByStaffId.get(staff.id);
            const statusTextColor =
              staff.status === 'Active'
                ? 'text-emerald-700 dark:text-emerald-400'
                : staff.status === 'On Leave'
                ? 'text-amber-700 dark:text-amber-400'
                : 'text-red-700 dark:text-red-400';

            const attendanceTextColor =
              todayRecord?.status === 'PRESENT'
                ? 'text-emerald-700 dark:text-emerald-400'
                : todayRecord?.status === 'LEAVE'
                ? 'text-amber-700 dark:text-amber-400'
                : todayRecord?.status === 'ABSENT'
                ? 'text-red-700 dark:text-red-400'
                : 'text-slate-500 dark:text-slate-400';

            return (
              <div key={staff.id} className="rounded-2xl liquid-glass p-5 flex flex-col justify-between gap-4">
                <div className="space-y-3">
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <h3 className="text-base font-bold text-slate-900 dark:text-slate-100 truncate">
                        {staff.name}
                      </h3>
                      <div className="text-xs text-slate-500 dark:text-slate-400 mt-0.5 flex flex-wrap items-center gap-x-1.5 gap-y-0.5">
                        <span>{staff.designation || 'Teacher'}</span>
                        {staff.qualification && (
                          <>
                            <span aria-hidden="true">·</span>
                            <span>{staff.qualification}</span>
                          </>
                        )}
                        {staff.specialization && (
                          <>
                            <span aria-hidden="true">·</span>
                            <span>{staff.specialization}</span>
                          </>
                        )}
                      </div>
                    </div>
                    <span className={`text-xs font-semibold shrink-0 ${statusTextColor}`}>
                      {staff.status}
                    </span>
                  </div>

                  <div className="grid grid-cols-2 gap-x-4 gap-y-1.5 text-xs pt-2 border-t border-slate-200/70 dark:border-slate-800">
                    <div>
                      <span className="text-slate-500 dark:text-slate-400">Subjects: </span>
                      <span className="text-slate-800 dark:text-slate-200 font-medium">
                        {staff.assignedSubjects || '—'}
                      </span>
                    </div>
                    <div>
                      <span className="text-slate-500 dark:text-slate-400">Classes: </span>
                      <span className="text-slate-800 dark:text-slate-200 font-medium">
                        {staff.assignedClasses || '—'}
                      </span>
                    </div>
                    <div>
                      <span className="text-slate-500 dark:text-slate-400">Phone: </span>
                      <span className="font-mono tabular-nums text-slate-800 dark:text-slate-200">
                        {staff.phoneNumber || '—'}
                      </span>
                    </div>
                    <div>
                      <span className="text-slate-500 dark:text-slate-400">Salary: </span>
                      <span className="font-mono tabular-nums font-semibold text-slate-900 dark:text-slate-100">
                        {currency} {Number(staff.monthlySalary || 0).toLocaleString()}
                      </span>
                      <span className="text-slate-500 dark:text-slate-400"> · {staff.salaryType}</span>
                    </div>
                  </div>

                  <div className="flex items-center justify-between text-xs pt-2 border-t border-slate-200/70 dark:border-slate-800">
                    <span className="text-slate-500 dark:text-slate-400">
                      Today ({todayDate}):{' '}
                      <strong className={attendanceTextColor}>
                        {todayRecord ? todayRecord.status : 'Not Marked'}
                      </strong>
                    </span>
                    {staff.cnic && (
                      <span className="font-mono tabular-nums text-slate-500 dark:text-slate-400">
                        CNIC: {staff.cnic}
                      </span>
                    )}
                  </div>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2.5 pt-1">
                  <button
                    onClick={() => setAttendanceTarget(staff)}
                    className="h-10 px-4 rounded-xl liquid-btn-blue text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer whitespace-nowrap"
                  >
                    <CalendarCheck2 className="w-4 h-4 shrink-0" />
                    <span>Mark Attendance</span>
                  </button>

                  <div className="flex flex-wrap items-center gap-1.5">
                    {staff.phoneNumber && (
                      <a
                        href={`tel:${staff.phoneNumber}`}
                        className="h-10 w-10 rounded-xl liquid-btn-outline inline-flex items-center justify-center"
                        title="Call"
                        aria-label={`Call ${staff.name}`}
                      >
                        <Phone className="w-4 h-4" />
                      </a>
                    )}
                    {(staff.whatsappNumber || staff.phoneNumber) && (
                      <button
                        onClick={() => openWhatsApp(staff.whatsappNumber || staff.phoneNumber, staff.name)}
                        className="h-10 w-10 rounded-xl liquid-btn-emerald inline-flex items-center justify-center cursor-pointer"
                        title="WhatsApp"
                        aria-label={`WhatsApp ${staff.name}`}
                      >
                        <MessageCircle className="w-4 h-4" />
                      </button>
                    )}
                    <button
                      onClick={() => setViewingStaff(staff)}
                      className="h-10 w-10 rounded-xl liquid-btn-outline inline-flex items-center justify-center cursor-pointer"
                      title="View Biodata"
                      aria-label={`View ${staff.name}`}
                    >
                      <Eye className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => {
                        setEditingStaff(staff);
                        setFormOpen(true);
                      }}
                      className="h-10 w-10 rounded-xl liquid-btn-outline inline-flex items-center justify-center cursor-pointer"
                      title="Edit Staff"
                      aria-label={`Edit ${staff.name}`}
                    >
                      <Pencil className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => setDeletingStaff(staff)}
                      className="h-10 w-10 rounded-xl liquid-btn-outline text-red-600 dark:text-red-400 inline-flex items-center justify-center cursor-pointer"
                      title="Delete Staff"
                      aria-label={`Delete ${staff.name}`}
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Staff Attendance Modal */}
      {attendanceTarget && (
        <StaffAttendanceModal
          staff={attendanceTarget}
          defaultDate={todayDate}
          existingRecords={staffAttendance.filter((a) => a.staffId === attendanceTarget.id)}
          onClose={() => setAttendanceTarget(null)}
          onSave={async (date, status, remarks) => {
            await onMarkStaffAttendance(attendanceTarget.id, date, status, remarks);
            setAttendanceTarget(null);
          }}
        />
      )}

      {/* Add / Edit Staff Biodata Modal */}
      {formOpen && (
        <StaffBiodataModal
          academyId={academyId}
          currency={currency}
          initial={editingStaff}
          onClose={() => setFormOpen(false)}
          onSave={async (payload) => {
            const err = await onSaveStaff(payload, editingStaff?.id);
            if (!err) setFormOpen(false);
            return err;
          }}
        />
      )}

      {/* View Biodata Modal */}
      {viewingStaff && (
        <StaffBiodataDetailModal
          staff={viewingStaff}
          currency={currency}
          recentAttendance={staffAttendance
            .filter((a) => a.staffId === viewingStaff.id)
            .sort((a, b) => b.date.localeCompare(a.date))
            .slice(0, 7)}
          onClose={() => setViewingStaff(null)}
          onMarkAttendance={() => {
            const target = viewingStaff;
            setViewingStaff(null);
            setAttendanceTarget(target);
          }}
        />
      )}

      {/* Delete Confirmation Modal */}
      {deletingStaff && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
            <h3 className="text-base font-bold text-slate-900 dark:text-slate-100">
              Delete Staff Record
            </h3>
            <p className="text-sm text-slate-600 dark:text-slate-300">
              Are you sure you want to delete <strong>{deletingStaff.name}</strong> and their staff attendance history?
            </p>
            <div className="flex justify-end gap-2">
              <button
                onClick={() => setDeletingStaff(null)}
                className="h-10 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer"
              >
                Cancel
              </button>
              <button
                onClick={async () => {
                  await onDeleteStaff(deletingStaff.id);
                  setDeletingStaff(null);
                }}
                className="h-10 px-4 rounded-xl liquid-btn-danger text-xs font-semibold cursor-pointer"
              >
                Delete
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function StaffAttendanceModal({
  staff,
  defaultDate,
  existingRecords,
  onClose,
  onSave,
}: {
  staff: StaffMember;
  defaultDate: string;
  existingRecords: StaffAttendanceRecord[];
  onClose: () => void;
  onSave: (date: string, status: AttendanceStatus, remarks: string) => Promise<void>;
}) {
  const [date, setDate] = useState(defaultDate);
  const initialForDate = existingRecords.find((r) => r.date === defaultDate);
  const [status, setStatus] = useState<AttendanceStatus>(initialForDate?.status ?? 'PRESENT');
  const [remarks, setRemarks] = useState(initialForDate?.remarks ?? '');
  const [saving, setSaving] = useState(false);

  function handleDateChange(nextDate: string) {
    setDate(nextDate);
    const match = existingRecords.find((r) => r.date === nextDate);
    if (match) {
      setStatus(match.status);
      setRemarks(match.remarks);
    }
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!date) return;
    setSaving(true);
    await onSave(date, status, remarks.trim());
    setSaving(false);
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
      <form onSubmit={handleSubmit} className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
        <div className="flex items-center justify-between gap-2">
          <div>
            <h3 className="text-base font-bold text-slate-900 dark:text-slate-100">
              Mark Staff Attendance
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              {staff.name} · {staff.designation}
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="h-8 w-8 rounded-lg liquid-btn-outline inline-flex items-center justify-center cursor-pointer"
            aria-label="Close"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="space-y-1.5">
          <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
            Attendance Date
          </label>
          <input
            type="date"
            required
            value={date}
            onChange={(e) => handleDateChange(e.target.value)}
            className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm font-mono tabular-nums text-slate-900 dark:text-slate-100"
          />
        </div>

        <div className="space-y-1.5">
          <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
            Status
          </label>
          <div className="grid grid-cols-3 gap-2">
            {(['PRESENT', 'ABSENT', 'LEAVE'] as AttendanceStatus[]).map((opt) => {
              const active = status === opt;
              const activeClass =
                opt === 'PRESENT'
                  ? 'bg-emerald-600 text-white border-emerald-600'
                  : opt === 'ABSENT'
                  ? 'bg-red-600 text-white border-red-600'
                  : 'bg-amber-600 text-white border-amber-600';
              return (
                <button
                  key={opt}
                  type="button"
                  onClick={() => setStatus(opt)}
                  className={`h-10 rounded-xl border text-xs font-semibold transition-all cursor-pointer ${
                    active
                      ? activeClass
                      : 'border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/80 text-slate-700 dark:text-slate-200'
                  }`}
                >
                  {opt}
                </button>
              );
            })}
          </div>
        </div>

        <div className="space-y-1.5">
          <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
            Remarks (Optional)
          </label>
          <input
            type="text"
            value={remarks}
            onChange={(e) => setRemarks(e.target.value)}
            placeholder="e.g., On time, Half-day leave, Substitute covered..."
            className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
          />
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onClose}
            className="h-10 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={saving}
            className="h-10 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer disabled:opacity-60"
          >
            {saving ? 'Saving...' : 'Save Attendance'}
          </button>
        </div>
      </form>
    </div>
  );
}

function StaffBiodataModal({
  academyId,
  currency,
  initial,
  onClose,
  onSave,
}: {
  academyId: number;
  currency: string;
  initial: StaffMember | null;
  onClose: () => void;
  onSave: (data: Omit<StaffMember, 'id' | 'createdAt'>) => Promise<string | null>;
}) {
  const [name, setName] = useState(initial?.name ?? '');
  const [fatherOrHusbandName, setFatherOrHusbandName] = useState(initial?.fatherOrHusbandName ?? '');
  const [cnic, setCnic] = useState(initial?.cnic ?? '');
  const [phoneNumber, setPhoneNumber] = useState(initial?.phoneNumber ?? '');
  const [whatsappNumber, setWhatsappNumber] = useState(initial?.whatsappNumber ?? '');
  const [email, setEmail] = useState(initial?.email ?? '');
  const [address, setAddress] = useState(initial?.address ?? '');
  const [qualification, setQualification] = useState(initial?.qualification ?? 'M.Phil');
  const [specialization, setSpecialization] = useState(initial?.specialization ?? '');
  const [designation, setDesignation] = useState(initial?.designation ?? 'Teacher');
  const [assignedSubjects, setAssignedSubjects] = useState(initial?.assignedSubjects ?? '');
  const [assignedClasses, setAssignedClasses] = useState(initial?.assignedClasses ?? '');
  const [joiningDate, setJoiningDate] = useState(initial?.joiningDate ?? new Date().toISOString().slice(0, 10));
  const [monthlySalary, setMonthlySalary] = useState(String(initial?.monthlySalary ?? 0));
  const [salaryType, setSalaryType] = useState(initial?.salaryType ?? 'Fixed Monthly');
  const [status, setStatus] = useState<'Active' | 'On Leave' | 'Inactive'>(initial?.status ?? 'Active');
  const [notes, setNotes] = useState(initial?.notes ?? '');
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!name.trim()) {
      setError('Staff full name is required.');
      return;
    }
    setSaving(true);
    const err = await onSave({
      academyId,
      name: name.trim(),
      fatherOrHusbandName: fatherOrHusbandName.trim(),
      cnic: cnic.trim(),
      phoneNumber: phoneNumber.trim(),
      whatsappNumber: whatsappNumber.trim(),
      email: email.trim(),
      address: address.trim(),
      qualification: qualification.trim(),
      specialization: specialization.trim(),
      designation: designation.trim() || 'Teacher',
      assignedSubjects: assignedSubjects.trim(),
      assignedClasses: assignedClasses.trim(),
      joiningDate: joiningDate.trim(),
      monthlySalary: Math.max(0, Number(monthlySalary) || 0),
      salaryType,
      status,
      notes: notes.trim(),
    });
    setSaving(false);
    if (err) setError(err);
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-2xl max-h-[90vh] overflow-y-auto rounded-2xl liquid-glass p-6 space-y-4"
      >
        <div className="flex items-center justify-between gap-2">
          <h3 className="text-base font-bold text-slate-900 dark:text-slate-100">
            {initial ? 'Edit Staff Biodata' : 'Add Staff / Teacher'}
          </h3>
          <button
            type="button"
            onClick={onClose}
            className="h-8 w-8 rounded-lg liquid-btn-outline inline-flex items-center justify-center cursor-pointer"
            aria-label="Close"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {error && (
          <div className="p-3 rounded-xl bg-red-500/10 border border-red-500/30 text-xs text-red-700 dark:text-red-300">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Full Name *</span>
            <input
              type="text"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Father / Husband Name</span>
            <input
              type="text"
              value={fatherOrHusbandName}
              onChange={(e) => setFatherOrHusbandName(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Department / Designation</span>
            <select
              value={DESIGNATION_PRESETS.includes(designation) ? designation : 'Teacher'}
              onChange={(e) => setDesignation(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            >
              {DESIGNATION_PRESETS.map((d) => (
                <option key={d} value={d}>{d}</option>
              ))}
            </select>
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Qualification</span>
            <select
              value={QUALIFICATION_PRESETS.includes(qualification) ? qualification : 'M.Phil'}
              onChange={(e) => setQualification(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            >
              {QUALIFICATION_PRESETS.map((q) => (
                <option key={q} value={q}>{q}</option>
              ))}
            </select>
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Specialization</span>
            <input
              type="text"
              value={specialization}
              onChange={(e) => setSpecialization(e.target.value)}
              placeholder="e.g., Physics, Mathematics"
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">CNIC</span>
            <input
              type="text"
              value={cnic}
              onChange={(e) => setCnic(e.target.value)}
              placeholder="35202-0000000-0"
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm font-mono tabular-nums text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Phone Number</span>
            <input
              type="text"
              value={phoneNumber}
              onChange={(e) => setPhoneNumber(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm font-mono tabular-nums text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">WhatsApp Number</span>
            <input
              type="text"
              value={whatsappNumber}
              onChange={(e) => setWhatsappNumber(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm font-mono tabular-nums text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Assigned Subjects</span>
            <input
              type="text"
              value={assignedSubjects}
              onChange={(e) => setAssignedSubjects(e.target.value)}
              placeholder="Physics, Chemistry"
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Assigned Classes</span>
            <input
              type="text"
              value={assignedClasses}
              onChange={(e) => setAssignedClasses(e.target.value)}
              placeholder="9th, 10th, 1st Year"
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Monthly Salary ({currency})</span>
            <input
              type="number"
              min={0}
              value={monthlySalary}
              onChange={(e) => setMonthlySalary(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm font-mono tabular-nums text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Salary Type</span>
            <select
              value={salaryType}
              onChange={(e) => setSalaryType(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            >
              {SALARY_TYPE_PRESETS.map((st) => (
                <option key={st} value={st}>{st}</option>
              ))}
            </select>
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Joining Date</span>
            <input
              type="date"
              value={joiningDate}
              onChange={(e) => setJoiningDate(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm font-mono tabular-nums text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Status</span>
            <select
              value={status}
              onChange={(e) => setStatus(e.target.value as 'Active' | 'On Leave' | 'Inactive')}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            >
              <option value="Active">Active</option>
              <option value="On Leave">On Leave</option>
              <option value="Inactive">Inactive</option>
            </select>
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Email</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1">
            <span className="font-medium text-slate-700 dark:text-slate-300">Address</span>
            <input
              type="text"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>

          <label className="space-y-1 sm:col-span-2">
            <span className="font-medium text-slate-700 dark:text-slate-300">Notes</span>
            <textarea
              rows={2}
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              className="w-full p-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/90 dark:bg-slate-800/90 text-sm text-slate-900 dark:text-slate-100"
            />
          </label>
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onClose}
            className="h-10 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={saving}
            className="h-10 px-5 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer disabled:opacity-60"
          >
            {saving ? 'Saving...' : initial ? 'Update Staff' : 'Save Staff'}
          </button>
        </div>
      </form>
    </div>
  );
}

function StaffBiodataDetailModal({
  staff,
  currency,
  recentAttendance,
  onClose,
  onMarkAttendance,
}: {
  staff: StaffMember;
  currency: string;
  recentAttendance: StaffAttendanceRecord[];
  onClose: () => void;
  onMarkAttendance: () => void;
}) {
  return (
    <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
      <div className="w-full max-w-lg max-h-[90vh] overflow-y-auto rounded-2xl liquid-glass p-6 space-y-4">
        <div className="flex items-start justify-between gap-2">
          <div>
            <h3 className="text-base font-bold text-slate-900 dark:text-slate-100">{staff.name}</h3>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              {staff.designation} · {staff.qualification} · {staff.status}
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="h-8 w-8 rounded-lg liquid-btn-outline inline-flex items-center justify-center cursor-pointer"
            aria-label="Close"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="grid grid-cols-2 gap-3 text-xs pt-2 border-t border-slate-200/70 dark:border-slate-800">
          <div>
            <div className="text-slate-500 dark:text-slate-400">Father / Husband</div>
            <div className="font-medium text-slate-900 dark:text-slate-100">{staff.fatherOrHusbandName || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">CNIC</div>
            <div className="font-mono tabular-nums text-slate-900 dark:text-slate-100">{staff.cnic || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Phone</div>
            <div className="font-mono tabular-nums text-slate-900 dark:text-slate-100">{staff.phoneNumber || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">WhatsApp</div>
            <div className="font-mono tabular-nums text-slate-900 dark:text-slate-100">{staff.whatsappNumber || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Specialization</div>
            <div className="font-medium text-slate-900 dark:text-slate-100">{staff.specialization || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Joining Date</div>
            <div className="font-mono tabular-nums text-slate-900 dark:text-slate-100">{staff.joiningDate || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Assigned Subjects</div>
            <div className="font-medium text-slate-900 dark:text-slate-100">{staff.assignedSubjects || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Assigned Classes</div>
            <div className="font-medium text-slate-900 dark:text-slate-100">{staff.assignedClasses || '—'}</div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Monthly Salary</div>
            <div className="font-mono tabular-nums font-semibold text-slate-900 dark:text-slate-100">
              {currency} {Number(staff.monthlySalary || 0).toLocaleString()} ({staff.salaryType})
            </div>
          </div>
          <div>
            <div className="text-slate-500 dark:text-slate-400">Email</div>
            <div className="text-slate-900 dark:text-slate-100 break-all">{staff.email || '—'}</div>
          </div>
          <div className="col-span-2">
            <div className="text-slate-500 dark:text-slate-400">Address</div>
            <div className="text-slate-900 dark:text-slate-100">{staff.address || '—'}</div>
          </div>
          {staff.notes && (
            <div className="col-span-2">
              <div className="text-slate-500 dark:text-slate-400">Notes</div>
              <div className="text-slate-900 dark:text-slate-100">{staff.notes}</div>
            </div>
          )}
        </div>

        <div className="pt-2 border-t border-slate-200/70 dark:border-slate-800 space-y-2">
          <div className="text-xs font-semibold text-slate-700 dark:text-slate-300">Recent Attendance</div>
          {recentAttendance.length === 0 ? (
            <div className="text-xs text-slate-500 dark:text-slate-400">No attendance marked yet.</div>
          ) : (
            <div className="divide-y divide-slate-200/60 dark:divide-slate-800 text-xs">
              {recentAttendance.map((rec) => (
                <div key={rec.id} className="py-1.5 flex items-center justify-between gap-2">
                  <span className="font-mono tabular-nums text-slate-700 dark:text-slate-300">{rec.date}</span>
                  <span className="text-slate-500 dark:text-slate-400 truncate flex-1">{rec.remarks}</span>
                  <span className="font-semibold text-slate-900 dark:text-slate-100">{rec.status}</span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onMarkAttendance}
            className="h-10 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer"
          >
            Mark Attendance
          </button>
          <button
            type="button"
            onClick={onClose}
            className="h-10 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
}
