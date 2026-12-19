import { ChangeEvent, FormEvent, useEffect, useState } from 'react';
import {
  Building2,
  Check,
  ChevronRight,
  Copy,
  Download,
  Fingerprint,
  HelpCircle,
  Info,
  KeyRound,
  LogOut,
  Plus,
  RefreshCw,
  ShieldCheck,
  Trash2,
  Upload,
  UserPlus,
  Users,
} from 'lucide-react';
import { AcademyProfile, AcademySettings, AcademySnapshot, Language, UserAccount, UserRole } from '../types/academy';
import { Translations } from '../i18n/translations';
import {
  PRESET_SECURITY_QUESTIONS,
  hasConfiguredRecoveryKey,
  hasConfiguredRecoveryQuestion,
} from '../utils/recovery';

interface SettingsViewProps {
  settings: AcademySettings;
  academyProfiles: AcademyProfile[];
  activeAcademy: AcademyProfile;
  staffMembers: UserAccount[];
  t: Translations;
  onSaveSettings: (next: AcademySettings) => Promise<void>;
  onSwitchAcademy: (academyId: number) => Promise<void>;
  onSaveAcademyProfile: (profile: AcademyProfile) => Promise<void>;
  onCreateAcademyProfile: (name: string) => Promise<void>;
  onDeleteAcademyProfile: (academyId: number) => Promise<void>;
  onAddStaffMember: (displayName: string, username: string, role: UserRole, passcode: string) => Promise<string | null>;
  onDeleteStaffMember: (id: number) => Promise<void>;
  onChangePin: (currentPin: string, newPin: string, confirmPin: string) => Promise<string | null>;
  onUpdateRecoveryQuestion: (currentPin: string, question: string, answer: string) => Promise<string | null>;
  onRegenerateRecoveryKey: (currentPin: string) => Promise<{ error?: string; recoveryKey?: string }>;
  onExportBackup: () => Promise<void>;
  onRestoreBackup: (snapshot: AcademySnapshot) => Promise<void>;
  onOpenAboutEms: () => void;
  onLogout: () => void;
}

const COLOR_SWATCHES = ['#1D4ED8', '#0F766E', '#6D28D9', '#BE123C', '#B45309', '#1E293B'];

export function SettingsView({
  settings,
  academyProfiles,
  activeAcademy,
  staffMembers,
  t,
  onSaveSettings,
  onSwitchAcademy,
  onSaveAcademyProfile,
  onCreateAcademyProfile,
  onDeleteAcademyProfile,
  onAddStaffMember,
  onDeleteStaffMember,
  onChangePin,
  onUpdateRecoveryQuestion,
  onRegenerateRecoveryKey,
  onExportBackup,
  onRestoreBackup,
  onOpenAboutEms,
  onLogout,
}: SettingsViewProps) {
  const [academyName, setAcademyName] = useState(activeAcademy.name);
  const [academyContact, setAcademyContact] = useState(activeAcademy.contactNumber);
  const [whatsappNumber, setWhatsappNumber] = useState(activeAcademy.whatsappNumber);
  const [academyAddress, setAcademyAddress] = useState(activeAcademy.address);
  const [pdfHeaderNote, setPdfHeaderNote] = useState(activeAcademy.pdfHeaderNote);
  const [logoDataUrl, setLogoDataUrl] = useState<string | undefined>(activeAcademy.logoDataUrl);
  const [profileImageDataUrl, setProfileImageDataUrl] = useState<string | undefined>(activeAcademy.profileImageDataUrl);
  const [primaryColor, setPrimaryColor] = useState(activeAcademy.primaryColor);
  const [secondaryColor, setSecondaryColor] = useState(activeAcademy.secondaryColor);
  const [currency, setCurrency] = useState(activeAcademy.currency);
  const [defaultFee, setDefaultFee] = useState(String(activeAcademy.defaultMonthlyFee));
  const [passingPct, setPassingPct] = useState(String(activeAcademy.passingPercentage));
  const [gradeAPlus, setGradeAPlus] = useState(String(activeAcademy.gradeAPlusThreshold));
  const [gradeA, setGradeA] = useState(String(activeAcademy.gradeAThreshold));
  const [gradeB, setGradeB] = useState(String(activeAcademy.gradeBThreshold));
  const [gradeC, setGradeC] = useState(String(activeAcademy.gradeCThreshold));
  const [gradeD, setGradeD] = useState(String(activeAcademy.gradeDThreshold));

  const [timeoutMins, setTimeoutMins] = useState(String(settings.sessionTimeoutMinutes));
  const [language, setLanguage] = useState<Language>(settings.language);
  const [isDarkMode, setIsDarkMode] = useState(settings.isDarkMode);
  const [savedNotice, setSavedNotice] = useState<string | null>(null);

  const [newAcademyName, setNewAcademyName] = useState('');
  const [currentPin, setCurrentPin] = useState('');
  const [newPin, setNewPin] = useState('');
  const [confirmPin, setConfirmPin] = useState('');
  const [pinFeedback, setPinFeedback] = useState<string | null>(null);

  const [recoveryPin, setRecoveryPin] = useState('');
  const [recoveryQuestionInput, setRecoveryQuestionInput] = useState(
    settings.recoveryQuestion || PRESET_SECURITY_QUESTIONS[0]
  );
  const [recoveryAnswerInput, setRecoveryAnswerInput] = useState('');
  const [recoveryFeedback, setRecoveryFeedback] = useState<{ text: string; isError: boolean } | null>(null);
  const [generatedKeyOnce, setGeneratedKeyOnce] = useState<string | null>(null);
  const [copiedRecoveryKey, setCopiedRecoveryKey] = useState(false);

  const [pendingRestore, setPendingRestore] = useState<AcademySnapshot | null>(null);
  const [staffName, setStaffName] = useState('');
  const [staffUsername, setStaffUsername] = useState('');
  const [staffRole, setStaffRole] = useState<UserRole>('TEACHER');
  const [staffPasscode, setStaffPasscode] = useState('');
  const [staffFeedback, setStaffFeedback] = useState<{ text: string; isError: boolean } | null>(null);

  useEffect(() => {
    setAcademyName(activeAcademy.name);
    setAcademyContact(activeAcademy.contactNumber);
    setWhatsappNumber(activeAcademy.whatsappNumber);
    setAcademyAddress(activeAcademy.address);
    setPdfHeaderNote(activeAcademy.pdfHeaderNote);
    setLogoDataUrl(activeAcademy.logoDataUrl);
    setProfileImageDataUrl(activeAcademy.profileImageDataUrl);
    setPrimaryColor(activeAcademy.primaryColor);
    setSecondaryColor(activeAcademy.secondaryColor);
    setCurrency(activeAcademy.currency);
    setDefaultFee(String(activeAcademy.defaultMonthlyFee));
    setPassingPct(String(activeAcademy.passingPercentage));
    setGradeAPlus(String(activeAcademy.gradeAPlusThreshold));
    setGradeA(String(activeAcademy.gradeAThreshold));
    setGradeB(String(activeAcademy.gradeBThreshold));
    setGradeC(String(activeAcademy.gradeCThreshold));
    setGradeD(String(activeAcademy.gradeDThreshold));
  }, [activeAcademy]);

  function handleImageUpload(e: ChangeEvent<HTMLInputElement>, setter: (val: string) => void) {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => setter(reader.result as string);
    reader.readAsDataURL(file);
  }

  async function handleSaveGeneral(e: FormEvent) {
    e.preventDefault();
    const updatedProfile: AcademyProfile = {
      ...activeAcademy,
      name: academyName.trim() || 'EMS Education System',
      logoDataUrl,
      profileImageDataUrl,
      contactNumber: academyContact.trim(),
      whatsappNumber: whatsappNumber.trim(),
      address: academyAddress.trim(),
      pdfHeaderNote: pdfHeaderNote.trim(),
      primaryColor,
      secondaryColor,
      currency: currency.trim() || 'PKR',
      defaultMonthlyFee: Number(defaultFee) || 3500,
      passingPercentage: Math.max(1, Math.min(100, Number(passingPct) || 33)),
      gradeAPlusThreshold: Number(gradeAPlus) || 90,
      gradeAThreshold: Number(gradeA) || 80,
      gradeBThreshold: Number(gradeB) || 70,
      gradeCThreshold: Number(gradeC) || 60,
      gradeDThreshold: Number(gradeD) || 50,
    };
    await onSaveAcademyProfile(updatedProfile);
    await onSaveSettings({
      ...settings,
      activeAcademyId: activeAcademy.id,
      academyName: updatedProfile.name,
      academyContact: updatedProfile.contactNumber,
      academyAddress: updatedProfile.address,
      whatsappNumber: updatedProfile.whatsappNumber,
      pdfHeaderNote: updatedProfile.pdfHeaderNote,
      logoDataUrl: updatedProfile.logoDataUrl,
      profileImageDataUrl: updatedProfile.profileImageDataUrl,
      primaryColor: updatedProfile.primaryColor,
      secondaryColor: updatedProfile.secondaryColor,
      currency: updatedProfile.currency,
      defaultMonthlyFee: updatedProfile.defaultMonthlyFee,
      passingPercentage: updatedProfile.passingPercentage,
      gradeAPlusThreshold: updatedProfile.gradeAPlusThreshold,
      gradeAThreshold: updatedProfile.gradeAThreshold,
      gradeBThreshold: updatedProfile.gradeBThreshold,
      gradeCThreshold: updatedProfile.gradeCThreshold,
      gradeDThreshold: updatedProfile.gradeDThreshold,
      sessionTimeoutMinutes: Math.max(1, Number(timeoutMins) || 15),
      language,
      isDarkMode,
    });
    setSavedNotice('Branding & academy settings saved permanently.');
    setTimeout(() => setSavedNotice(null), 2500);
  }

  async function handleCreateAcademy(e: FormEvent) {
    e.preventDefault();
    if (!newAcademyName.trim()) return;
    await onCreateAcademyProfile(newAcademyName.trim());
    setNewAcademyName('');
  }

  async function handlePinSubmit(e: FormEvent) {
    e.preventDefault();
    const err = await onChangePin(currentPin, newPin, confirmPin);
    if (err) {
      setPinFeedback(err);
    } else {
      setPinFeedback('PIN updated successfully.');
      setCurrentPin('');
      setNewPin('');
      setConfirmPin('');
    }
  }

  async function handleRecoveryQuestionSubmit(e: FormEvent) {
    e.preventDefault();
    setRecoveryFeedback(null);
    const err = await onUpdateRecoveryQuestion(recoveryPin, recoveryQuestionInput, recoveryAnswerInput);
    if (err) {
      setRecoveryFeedback({ text: err, isError: true });
    } else {
      setRecoveryFeedback({ text: 'Security question and recovery answer updated.', isError: false });
      setRecoveryPin('');
      setRecoveryAnswerInput('');
    }
  }

  async function handleRegenerateKeyClick() {
    setRecoveryFeedback(null);
    const result = await onRegenerateRecoveryKey(recoveryPin);
    if (result.error) {
      setRecoveryFeedback({ text: result.error, isError: true });
    } else if (result.recoveryKey) {
      setRecoveryPin('');
      setGeneratedKeyOnce(result.recoveryKey);
      setCopiedRecoveryKey(false);
    }
  }

  const questionConfigured = hasConfiguredRecoveryQuestion(settings);
  const keyConfigured = hasConfiguredRecoveryKey(settings);

  function handleSelectBackupFile(e: ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result)) as AcademySnapshot;
        const isEmsOrLegacyBackup =
          typeof parsed.app === 'string' &&
          (parsed.app === 'EMS' ||
            parsed.app === 'EMS — Education Management System' ||
            (Array.isArray(parsed.students) && Array.isArray(parsed.attendance) && Array.isArray(parsed.fee_payments)));
        if (!isEmsOrLegacyBackup || !Array.isArray(parsed.students)) {
          setSavedNotice('Invalid EMS backup file.');
          return;
        }
        setPendingRestore(parsed);
      } catch {
        setSavedNotice('Could not parse JSON backup file.');
      }
    };
    reader.readAsText(file);
    e.target.value = '';
  }

  async function handleAddStaffSubmit(e: FormEvent) {
    e.preventDefault();
    setStaffFeedback(null);
    const err = await onAddStaffMember(staffName, staffUsername, staffRole, staffPasscode);
    if (err) {
      setStaffFeedback({ text: err, isError: true });
    } else {
      setStaffFeedback({ text: 'Staff member added to directory.', isError: false });
      setStaffName('');
      setStaffUsername('');
      setStaffPasscode('');
    }
  }

  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <form
        onSubmit={handleSaveGeneral}
        className="rounded-2xl liquid-glass p-6 space-y-4"
      >
        <h3 className="text-base font-semibold">1. Institution Profile, Branding &amp; Grading</h3>

        <div className="flex flex-wrap items-center gap-4">
          <div className="flex items-center gap-3">
            <div className="w-14 h-14 rounded-xl bg-gradient-to-br from-[#1B73F5] to-[#4D2ED9] p-1 border border-slate-200 dark:border-slate-700 flex items-center justify-center overflow-hidden">
              <img
                src={logoDataUrl || '/ems-logo.png'}
                alt="Institution Logo"
                className="w-full h-full object-contain rounded-lg"
              />
            </div>
            <label className="h-9 inline-flex items-center justify-center px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer">
              Change Logo
              <input type="file" accept="image/*" onChange={(e) => handleImageUpload(e, setLogoDataUrl)} className="hidden" />
            </label>
          </div>

          <div className="flex items-center gap-3">
            {profileImageDataUrl ? (
              <img
                src={profileImageDataUrl}
                alt="Campus Profile"
                className="w-14 h-14 rounded-xl object-cover border border-slate-200 dark:border-slate-700"
              />
            ) : (
              <div className="w-14 h-14 rounded-xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-slate-400">
                <Building2 className="w-5 h-5" />
              </div>
            )}
            <label className="h-9 inline-flex items-center justify-center px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer">
              Profile Image
              <input
                type="file"
                accept="image/*"
                onChange={(e) => handleImageUpload(e, setProfileImageDataUrl)}
                className="hidden"
              />
            </label>
          </div>
        </div>

        <div className="space-y-3">
          <div>
            <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Institution Name</label>
            <input
              value={academyName}
              onChange={(e) => setAcademyName(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
            />
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Contact Number</label>
              <input
                value={academyContact}
                onChange={(e) => setAcademyContact(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">WhatsApp Number</label>
              <input
                value={whatsappNumber}
                onChange={(e) => setWhatsappNumber(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Address</label>
            <input
              value={academyAddress}
              onChange={(e) => setAcademyAddress(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">
              PDF Document Motto / Header Note
            </label>
            <input
              value={pdfHeaderNote}
              onChange={(e) => setPdfHeaderNote(e.target.value)}
              className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-1">
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Primary Color</label>
              <div className="flex items-center gap-2">
                <input
                  type="color"
                  value={primaryColor}
                  onChange={(e) => setPrimaryColor(e.target.value)}
                  className="w-9 h-9 rounded-lg border border-slate-200 dark:border-slate-700 cursor-pointer"
                />
                <div className="flex gap-1.5">
                  {COLOR_SWATCHES.map((hex) => (
                    <button
                      type="button"
                      key={hex}
                      onClick={() => setPrimaryColor(hex)}
                      className="w-5 h-5 rounded-full border border-white/60 cursor-pointer"
                      style={{ backgroundColor: hex }}
                      title={hex}
                    />
                  ))}
                </div>
              </div>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Secondary Color</label>
              <div className="flex items-center gap-2">
                <input
                  type="color"
                  value={secondaryColor}
                  onChange={(e) => setSecondaryColor(e.target.value)}
                  className="w-9 h-9 rounded-lg border border-slate-200 dark:border-slate-700 cursor-pointer"
                />
                <div className="flex gap-1.5">
                  {COLOR_SWATCHES.map((hex) => (
                    <button
                      type="button"
                      key={hex}
                      onClick={() => setSecondaryColor(hex)}
                      className="w-5 h-5 rounded-full border border-white/60 cursor-pointer"
                      style={{ backgroundColor: hex }}
                      title={hex}
                    />
                  ))}
                </div>
              </div>
            </div>
          </div>

          <div className="grid grid-cols-3 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Currency</label>
              <input
                value={currency}
                onChange={(e) => setCurrency(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Default Fee</label>
              <input
                type="number"
                value={defaultFee}
                onChange={(e) => setDefaultFee(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 dark:text-slate-400 mb-1">Timeout (min)</label>
              <input
                type="number"
                min={1}
                value={timeoutMins}
                onChange={(e) => setTimeoutMins(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
            </div>
          </div>

          <div className="pt-2 border-t border-slate-100 dark:border-slate-800 space-y-2">
            <div className="text-xs font-semibold text-slate-700 dark:text-slate-300">
              Result Passing % & Grade Thresholds
            </div>
            <div className="grid grid-cols-3 sm:grid-cols-6 gap-2">
              <MiniNumber label="Pass %" value={passingPct} onChange={setPassingPct} />
              <MiniNumber label="A+ >=" value={gradeAPlus} onChange={setGradeAPlus} />
              <MiniNumber label="A >=" value={gradeA} onChange={setGradeA} />
              <MiniNumber label="B >=" value={gradeB} onChange={setGradeB} />
              <MiniNumber label="C >=" value={gradeC} onChange={setGradeC} />
              <MiniNumber label="D >=" value={gradeD} onChange={setGradeD} />
            </div>
          </div>

          <div className="flex items-center justify-between pt-2">
            <span className="text-sm font-medium">Language &amp; Direction</span>
            <div className="liquid-tab-bar">
              <button
                type="button"
                onClick={() => setLanguage('en')}
                className={`h-8 px-3 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
                  language === 'en'
                    ? 'liquid-btn-blue shadow-sm'
                    : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                English (LTR)
              </button>
              <button
                type="button"
                onClick={() => setLanguage('ur')}
                className={`h-8 px-3 rounded-xl text-xs font-semibold transition-all cursor-pointer inline-flex items-center justify-center whitespace-nowrap ${
                  language === 'ur'
                    ? 'liquid-btn-blue shadow-sm'
                    : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                اردو (RTL)
              </button>
            </div>
          </div>

          <label className="flex items-center justify-between pt-1 cursor-pointer">
            <span className="text-sm font-medium">Dark Mode</span>
            <input type="checkbox" checked={isDarkMode} onChange={(e) => setIsDarkMode(e.target.checked)} className="w-4 h-4" />
          </label>
        </div>

        {savedNotice && <p className="text-xs font-medium text-emerald-600 dark:text-emerald-400">{savedNotice}</p>}

        <button type="submit" className="w-full h-10 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer">
          {t.actions.save}
        </button>
      </form>

      <div className="space-y-6">
        <div className="rounded-2xl liquid-glass p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-semibold">2. Multi-Institution Profiles</h3>
            <span className="text-xs text-slate-500 tabular-nums">{academyProfiles.length} active</span>
          </div>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            Isolate student records, fees, attendance, study plans, and exams per campus or institution profile.
          </p>

          <div className="divide-y divide-slate-100 dark:divide-slate-800">
            {academyProfiles.map((prof) => {
              const isCurrent = prof.id === activeAcademy.id;
              return (
                <div key={prof.id} className="py-2.5 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-sm font-semibold truncate">{prof.name}</div>
                    <div className="text-xs text-slate-500 truncate">{prof.address}</div>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      onClick={() => onSwitchAcademy(prof.id)}
                      disabled={isCurrent}
                      className={`h-8 px-3 rounded-xl text-xs font-semibold inline-flex items-center justify-center whitespace-nowrap ${
                        isCurrent
                          ? 'bg-emerald-600 text-white cursor-default'
                          : 'liquid-btn-outline cursor-pointer'
                      }`}
                    >
                      {isCurrent ? 'Active' : 'Switch'}
                    </button>
                    {academyProfiles.length > 1 && !isCurrent && (
                      <button
                        type="button"
                        onClick={() => onDeleteAcademyProfile(prof.id)}
                        className="p-1.5 rounded-lg text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 cursor-pointer"
                        title="Delete Institution Profile"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>

          <form onSubmit={handleCreateAcademy} className="flex gap-2 pt-1">
            <input
              value={newAcademyName}
              onChange={(e) => setNewAcademyName(e.target.value)}
              placeholder="New school / academy / campus name..."
              className="flex-1 h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-xs"
            />
            <button
              type="submit"
              className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap"
            >
              <Plus className="w-3.5 h-3.5 shrink-0" />
              <span>Add Campus</span>
            </button>
          </form>
        </div>

        <div className="rounded-2xl liquid-glass p-6 space-y-4">
          <div className="flex items-center justify-between gap-2">
            <h3 className="text-base font-semibold flex items-center gap-2">
              <Users className="w-4 h-4 text-blue-700 dark:text-blue-400" />
              <span>3. Teachers &amp; Staff Directory</span>
            </h3>
            <span className="text-xs text-slate-500 tabular-nums">
              {staffMembers.length} staff + Admin
            </span>
          </div>

          {staffMembers.length === 0 ? (
            <p className="text-xs text-slate-500 dark:text-slate-400">
              No teachers or staff accounts added yet. Add faculty or accountant profiles below.
            </p>
          ) : (
            <div className="divide-y divide-slate-200/70 dark:divide-white/10">
              {staffMembers.map((member) => (
                <div key={member.id} className="py-2.5 flex items-center justify-between gap-2">
                  <div className="min-w-0">
                    <div className="text-sm font-semibold truncate">{member.displayName}</div>
                    <div className="text-xs text-blue-700 dark:text-blue-300 font-medium">
                      @{member.username} · {member.role}
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => onDeleteStaffMember(member.id)}
                    className="p-1.5 rounded-lg text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 cursor-pointer"
                    title="Delete Staff Member"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              ))}
            </div>
          )}

          <form onSubmit={handleAddStaffSubmit} className="space-y-2.5 pt-2 border-t border-slate-200/70 dark:border-white/10">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
              <input
                value={staffName}
                onChange={(e) => setStaffName(e.target.value)}
                placeholder="Full Name (e.g. Sir Ahmad)"
                required
                className="px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/70 dark:bg-slate-800/70 text-xs"
              />
              <input
                value={staffUsername}
                onChange={(e) => setStaffUsername(e.target.value)}
                placeholder="Username / Code"
                required
                className="px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/70 dark:bg-slate-800/70 text-xs"
              />
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
              <select
                value={staffRole}
                onChange={(e) => setStaffRole(e.target.value as UserRole)}
                className="h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-xs"
              >
                <option value="TEACHER">TEACHER</option>
                <option value="ACCOUNTANT">ACCOUNTANT</option>
              </select>
              <input
                type="password"
                value={staffPasscode}
                onChange={(e) => setStaffPasscode(e.target.value)}
                placeholder="Passcode (default 1234)"
                className="h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-xs"
              />
              <button
                type="submit"
                className="h-10 inline-flex items-center justify-center gap-1.5 px-3 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap"
              >
                <UserPlus className="w-3.5 h-3.5 shrink-0" />
                <span>Add Staff</span>
              </button>
            </div>
            {staffFeedback && (
              <p className={`text-xs font-medium ${staffFeedback.isError ? 'text-red-600 dark:text-red-400' : 'text-emerald-600 dark:text-emerald-400'}`}>
                {staffFeedback.text}
              </p>
            )}
          </form>
        </div>

        <div className="rounded-2xl liquid-glass p-6 space-y-4">
          <h3 className="text-base font-semibold">4. Backup &amp; Data Safety (v2.0 – v7.0 Compatible)</h3>
          <p className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
            Last Backup: {settings.lastBackupDate || 'Never backed up'}
          </p>
          <div className="flex flex-wrap gap-3">
            <button
              type="button"
              onClick={onExportBackup}
              className="h-10 inline-flex items-center justify-center gap-2 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap"
            >
              <Download className="w-4 h-4 shrink-0" />
              <span>{t.actions.exportBackup}</span>
            </button>
            <label className="h-10 inline-flex items-center justify-center gap-2 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap">
              <Upload className="w-4 h-4 shrink-0" />
              <span>{t.actions.importBackup}</span>
              <input type="file" accept="application/json" onChange={handleSelectBackupFile} className="hidden" />
            </label>
          </div>
        </div>

        <div className="rounded-2xl liquid-glass p-6 space-y-5">
          <form onSubmit={handlePinSubmit} className="space-y-3">
            <div className="flex items-center justify-between gap-2">
              <h3 className="text-base font-semibold flex items-center gap-2">
                <KeyRound className="w-4 h-4 text-violet-600" />
                5. App Lock &amp; Security
              </h3>
              <button type="button" onClick={onLogout} className="h-8 px-3 rounded-xl liquid-btn-outline inline-flex items-center gap-1.5 text-xs font-semibold text-red-600 dark:text-red-400 cursor-pointer whitespace-nowrap">
                <LogOut className="w-3.5 h-3.5 shrink-0" />
                <span>{t.auth.logout}</span>
              </button>
            </div>
            <div className="rounded-xl bg-slate-50 dark:bg-slate-800/70 px-3.5 py-2.5 flex items-start gap-2.5 text-xs text-slate-600 dark:text-slate-300">
              <Fingerprint className="w-4 h-4 text-blue-700 dark:text-blue-400 shrink-0 mt-0.5" />
              <span>
                Android APK builds include hardware <strong>Fingerprint / Biometric Unlock</strong> via Android BiometricPrompt with App PIN fallback.
              </span>
            </div>
            <input type="password" required placeholder="Current PIN" value={currentPin} onChange={(e) => setCurrentPin(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
            <input type="password" required minLength={4} placeholder="New PIN (min 4 chars)" value={newPin} onChange={(e) => setNewPin(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
            <input type="password" required minLength={4} placeholder="Confirm New PIN" value={confirmPin} onChange={(e) => setConfirmPin(e.target.value)} className="w-full h-10 px-3 rounded-xl border border-slate-200 dark:border-slate-700 bg-white/80 dark:bg-slate-800/90 text-slate-900 dark:text-slate-100 text-sm" />
            {pinFeedback && <p className="text-xs font-medium text-blue-700 dark:text-blue-400">{pinFeedback}</p>}
            <button type="submit" className="h-10 px-4 rounded-xl liquid-btn-blue text-xs font-semibold inline-flex items-center justify-center cursor-pointer">
              Update PIN
            </button>
          </form>

          <div className="pt-4 border-t border-slate-200 dark:border-slate-800 space-y-3">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2 text-sm font-semibold">
                <HelpCircle className="w-4 h-4 text-blue-600" />
                <span>Offline Password Recovery</span>
              </div>
              <span
                className={`text-[11px] font-semibold px-2.5 py-0.5 rounded-md ${
                  questionConfigured || keyConfigured
                    ? 'bg-emerald-50 text-emerald-700 dark:bg-emerald-950/50 dark:text-emerald-300'
                    : 'bg-amber-50 text-amber-700 dark:bg-amber-950/50 dark:text-amber-300'
                }`}
              >
                {questionConfigured && keyConfigured
                  ? 'Question + Key Active'
                  : questionConfigured || keyConfigured
                  ? 'Partially Configured'
                  : 'Not Configured'}
              </span>
            </div>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Security Question: <strong>{questionConfigured ? 'Configured' : 'Not set'}</strong> · Backup Recovery Key:{' '}
              <strong>{keyConfigured ? 'Active (hashed)' : 'Not generated'}</strong>
            </p>

            <form onSubmit={handleRecoveryQuestionSubmit} className="space-y-2.5">
              <input
                type="password"
                required
                placeholder="Confirm Current PIN to modify recovery"
                value={recoveryPin}
                onChange={(e) => setRecoveryPin(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
              <input
                type="text"
                required
                minLength={5}
                placeholder="Security Question"
                value={recoveryQuestionInput}
                onChange={(e) => setRecoveryQuestionInput(e.target.value)}
                list="ems-preset-questions"
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />
              <datalist id="ems-preset-questions">
                {PRESET_SECURITY_QUESTIONS.map((q) => (
                  <option key={q} value={q} />
                ))}
              </datalist>
              <input
                type="password"
                required
                minLength={2}
                placeholder="New Recovery Answer (stored salted & hashed)"
                value={recoveryAnswerInput}
                onChange={(e) => setRecoveryAnswerInput(e.target.value)}
                className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-sm"
              />

              {recoveryFeedback && (
                <p
                  className={`text-xs font-medium ${
                    recoveryFeedback.isError
                      ? 'text-red-600 dark:text-red-400'
                      : 'text-emerald-600 dark:text-emerald-400'
                  }`}
                >
                  {recoveryFeedback.text}
                </p>
              )}

              <div className="flex flex-wrap gap-2">
                <button
                  type="submit"
                  className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-blue text-xs font-semibold cursor-pointer whitespace-nowrap"
                >
                  <ShieldCheck className="w-3.5 h-3.5 shrink-0" />
                  <span>Save Security Question</span>
                </button>
                <button
                  type="button"
                  onClick={handleRegenerateKeyClick}
                  className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap"
                >
                  <RefreshCw className="w-3.5 h-3.5 shrink-0" />
                  <span>{keyConfigured ? 'Regenerate Recovery Key' : 'Generate Recovery Key'}</span>
                </button>
              </div>
            </form>
          </div>
        </div>

        <button
          type="button"
          onClick={onOpenAboutEms}
          className="w-full text-start rounded-2xl liquid-glass p-5 hover:border-blue-400 dark:hover:border-blue-700 transition-all cursor-pointer flex items-center justify-between gap-4"
        >
          <div className="flex items-center gap-3.5 min-w-0">
            <div className="w-12 h-12 rounded-xl bg-gradient-to-br from-[#1B73F5] to-[#4D2ED9] p-1 border border-white/80 dark:border-white/20 flex items-center justify-center overflow-hidden shrink-0">
              <img
                src="/ems-logo.png"
                alt="EMS"
                className="w-full h-full object-contain rounded-lg"
              />
            </div>
            <div className="min-w-0">
              <div className="flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-slate-100">
                <Info className="w-4 h-4 text-blue-700 dark:text-blue-400 shrink-0" />
                <span>6. About EMS — Version 7.0</span>
              </div>
              <p className="text-xs text-slate-600 dark:text-slate-400 mt-0.5 truncate">
                Education Management System · Created &amp; Developed by Muhammad Aliyaan Umar
              </p>
            </div>
          </div>
          <ChevronRight className="w-4 h-4 text-slate-400 shrink-0" />
        </button>
      </div>

      {generatedKeyOnce && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
            <h3 className="text-lg font-bold">{t.auth.recoveryKeyRevealTitle}</h3>
            <p className="text-xs text-slate-600 dark:text-slate-300 leading-relaxed">
              {t.auth.recoveryKeyRevealNote}
            </p>
            <div className="py-3 px-4 rounded-xl border border-amber-200 dark:border-amber-800 bg-amber-50 dark:bg-amber-950/30 font-mono text-base font-bold tracking-widest text-center text-slate-900 dark:text-slate-100 select-all">
              {generatedKeyOnce}
            </div>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={async () => {
                  try {
                    await navigator.clipboard.writeText(generatedKeyOnce);
                    setCopiedRecoveryKey(true);
                  } catch {
                    setCopiedRecoveryKey(false);
                  }
                }}
                className="h-10 inline-flex items-center justify-center gap-1.5 px-4 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer"
              >
                {copiedRecoveryKey ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                <span>{copiedRecoveryKey ? t.auth.copied : t.auth.copyKeyBtn}</span>
              </button>
              <button
                type="button"
                onClick={() => {
                  setGeneratedKeyOnce(null);
                  setRecoveryFeedback({ text: 'New backup recovery key saved securely.', isError: false });
                }}
                className="h-10 px-4 rounded-xl liquid-btn-blue text-xs font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                Done
              </button>
            </div>
          </div>
        </div>
      )}

      {pendingRestore && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl liquid-glass p-6 space-y-4">
            <h3 className="text-lg font-bold">Confirm Backup Restore</h3>
            <div className="text-sm text-slate-600 dark:text-slate-300 space-y-1 tabular-nums">
              <p>Backup Version: <strong>{pendingRestore.version || '2.0.0'}</strong> · Exported: <strong>{pendingRestore.exportedAt}</strong></p>
              <p>
                Students: {pendingRestore.students.length} · Attendance: {pendingRestore.attendance.length} · Fees:{' '}
                {pendingRestore.fee_payments.length}
              </p>
              <p className="text-red-600 dark:text-red-400 font-medium pt-1">
                Restoring will overwrite existing local records. Continue?
              </p>
            </div>
            <div className="flex justify-end gap-2">
              <button onClick={() => setPendingRestore(null)} className="h-10 px-4 rounded-xl liquid-btn-outline text-sm font-semibold inline-flex items-center justify-center cursor-pointer">
                {t.actions.cancel}
              </button>
              <button
                onClick={async () => {
                  await onRestoreBackup(pendingRestore);
                  setPendingRestore(null);
                  setSavedNotice('Database restored successfully.');
                }}
                className="h-10 px-4 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
              >
                Restore Data
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function MiniNumber({
  label,
  value,
  onChange,
}: {
  label: string;
  value: string;
  onChange: (v: string) => void;
}) {
  return (
    <div>
      <label className="block text-[11px] text-slate-500 mb-0.5">{label}</label>
      <input
        type="number"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full px-2 py-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-xs font-mono tabular-nums"
      />
    </div>
  );
}
