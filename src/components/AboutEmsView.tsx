import { Award, BookOpenCheck, CheckCircle2, FileText, GraduationCap, ShieldCheck, Users, Wallet } from 'lucide-react';

export function AboutEmsView() {
  const institutions = [
    'Schools',
    'Academies',
    'Colleges',
    'AIOU Study Centers',
    'Coaching Centers',
  ];

  const features = [
    {
      icon: Users,
      title: 'Liquid Glass UI & Student Profiles',
      desc: 'Frosted Liquid Glass design for light and dark themes, 6-section admission workflow, student photos, and analytics.',
    },
    {
      icon: CheckCircle2,
      title: 'Attendance & 1-Tap WhatsApp Alerts',
      desc: 'Daily attendance register, bulk class marking, monthly calendar heatmap, and instant bilingual absence alerts.',
    },
    {
      icon: Wallet,
      title: 'Fees, Receipts & WhatsApp Notices',
      desc: 'Partial/full fee collection, pending balance tracking, branded PDF receipts, and bilingual WhatsApp fee reminders/receipts.',
    },
    {
      icon: GraduationCap,
      title: 'DMC Cards, Bulk Marks & AIOU Curriculum',
      desc: 'Bulk class marks entry, Punjab & AIOU (Matric/FA/BA/BS) templates with course codes, ordinal ranks, and DMC PDFs.',
    },
    {
      icon: BookOpenCheck,
      title: 'Study Planner, Timetables & Staff',
      desc: 'Daily, weekly, monthly, and exam study plans paired with timetables, notice board, and teachers/staff directory.',
    },
    {
      icon: ShieldCheck,
      title: 'Offline-First Security & Biometrics',
      desc: '100% local database storage, salted PIN + recovery key, JSON/ZIP backup & restore, and Android Fingerprint unlock.',
    },
  ];

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div className="rounded-3xl bg-gradient-to-br from-indigo-600 via-blue-600 to-cyan-600 text-white p-6 sm:p-8 text-center space-y-4 shadow-2xl border border-white/25 relative overflow-hidden">
        <div className="pointer-events-none absolute -top-16 -end-16 w-48 h-48 rounded-full bg-white/15 blur-2xl" />
        <div className="flex justify-center relative z-10">
          <div className="w-24 h-24 rounded-3xl bg-white/15 p-2 border-2 border-white/60 shadow-xl flex items-center justify-center overflow-hidden">
            <img
              src="/ems-logo.png"
              alt="EMS — Education Management System"
              className="w-full h-full object-contain rounded-2xl"
            />
          </div>
        </div>
        <div className="space-y-1.5 relative z-10">
          <h2 className="text-3xl font-extrabold tracking-tight text-white">EMS</h2>
          <p className="text-base font-semibold text-white/90">Education Management System</p>
          <p className="text-xs font-semibold tracking-wide uppercase text-cyan-100 pt-0.5">
            Application Version 7.0
          </p>
        </div>
        <p className="text-sm text-white/90 max-w-2xl mx-auto leading-relaxed relative z-10">
          EMS v7.0 is a complete, offline-first Spatial Liquid Glass institutional administration suite engineered for reliable daily
          academic, financial, staff, and student operations without external cloud dependencies.
        </p>
      </div>

      <div className="rounded-2xl liquid-glass p-6 space-y-4">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-slate-100">
          <FileText className="w-4 h-4 text-blue-700 dark:text-blue-400" />
          <span>Built For Educational Institutions</span>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-2.5">
          {institutions.map((item) => (
            <div
              key={item}
              className="px-3 py-2.5 rounded-xl bg-white/60 dark:bg-slate-800/70 border border-white/60 dark:border-white/10 text-center text-xs font-semibold text-slate-800 dark:text-slate-200"
            >
              {item}
            </div>
          ))}
        </div>
      </div>

      <div className="rounded-2xl liquid-glass p-6 space-y-4">
        <h3 className="text-sm font-semibold text-slate-900 dark:text-slate-100">Core Capabilities (v7.0)</h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {features.map((f) => {
            const Icon = f.icon;
            return (
              <div
                key={f.title}
                className="p-4 rounded-xl bg-white/60 dark:bg-slate-800/60 border border-white/70 dark:border-white/10 flex items-start gap-3"
              >
                <div className="w-9 h-9 rounded-xl liquid-btn-blue flex items-center justify-center shrink-0">
                  <Icon className="w-4 h-4 text-white" />
                </div>
                <div className="space-y-1">
                  <div className="text-sm font-semibold text-slate-900 dark:text-slate-100">{f.title}</div>
                  <p className="text-xs text-slate-600 dark:text-slate-400 leading-relaxed">{f.desc}</p>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      <div className="rounded-2xl liquid-glass p-6 text-center space-y-2">
        <div className="inline-flex items-center justify-center w-9 h-9 rounded-xl liquid-btn-blue mx-auto">
          <Award className="w-4 h-4 text-white" />
        </div>
        <div className="text-[11px] font-bold tracking-widest uppercase text-blue-700 dark:text-blue-400">
          PREPARED BY
        </div>
        <div className="text-lg font-extrabold text-slate-900 dark:text-slate-100">
          Muhammad Aliyaan Umar
        </div>
        <p className="text-xs font-medium text-slate-600 dark:text-slate-400">
          Created &amp; Developed by Muhammad Aliyaan Umar · EMS Version 7.0
        </p>
      </div>
    </div>
  );
}
