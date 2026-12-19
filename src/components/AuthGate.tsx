import { FormEvent, useState } from 'react';
import {
  ArrowLeft,
  Check,
  CheckCircle2,
  Copy,
  Eye,
  EyeOff,
  HelpCircle,
  KeyRound,
  Lock,
  Moon,
  ShieldAlert,
  ShieldCheck,
  Sun,
} from 'lucide-react';
import { Translations } from '../i18n/translations';
import { PRESET_SECURITY_QUESTIONS, RecoveryMethod } from '../utils/recovery';

interface AuthGateProps {
  mode: 'setup' | 'login' | 'recovery-reveal';
  academyName: string;
  logoDataUrl?: string;
  t: Translations;
  error: string | null;
  successNotice: string | null;
  setupRecoveryKey?: string | null;
  recoveryQuestion?: string;
  hasRecoveryQuestion: boolean;
  hasRecoveryKey: boolean;
  isDarkMode?: boolean;
  onToggleTheme?: () => void;
  onSetupPin: (
    pin: string,
    confirmPin: string,
    recoveryQuestion: string,
    recoveryAnswer: string
  ) => Promise<void>;
  onCompleteSetup: () => void;
  onLogin: (pin: string) => Promise<void>;
  onVerifyRecovery: (method: RecoveryMethod, secret: string) => Promise<string | null>;
  onResetPasswordWithRecovery: (newPin: string, confirmNewPin: string) => Promise<string | null>;
  onCancelRecovery: () => void;
}

type LoginSubView = 'login' | 'forgot-verify' | 'forgot-reset';

export function AuthGate({
  mode,
  academyName,
  logoDataUrl,
  t,
  error,
  successNotice,
  setupRecoveryKey,
  recoveryQuestion,
  hasRecoveryQuestion,
  hasRecoveryKey,
  isDarkMode,
  onToggleTheme,
  onSetupPin,
  onCompleteSetup,
  onLogin,
  onVerifyRecovery,
  onResetPasswordWithRecovery,
  onCancelRecovery,
}: AuthGateProps) {
  const [pin, setPin] = useState('');
  const [confirmPin, setConfirmPin] = useState('');
  const [selectedQuestion, setSelectedQuestion] = useState<string>(PRESET_SECURITY_QUESTIONS[0]);
  const [customQuestion, setCustomQuestion] = useState('');
  const [recoveryAnswer, setRecoveryAnswer] = useState('');
  const [showSetupAnswer, setShowSetupAnswer] = useState(false);

  const [subView, setSubView] = useState<LoginSubView>('login');
  const [recoveryMethod, setRecoveryMethod] = useState<RecoveryMethod>(
    hasRecoveryQuestion ? 'question' : 'key'
  );
  const [verifySecret, setVerifySecret] = useState('');
  const [newResetPin, setNewResetPin] = useState('');
  const [confirmResetPin, setConfirmResetPin] = useState('');
  const [localError, setLocalError] = useState<string | null>(null);
  const [copiedKey, setCopiedKey] = useState(false);
  const [busy, setBusy] = useState(false);

  const isCustomQuestion = selectedQuestion === '__custom__';
  const effectiveSetupQuestion = isCustomQuestion ? customQuestion : selectedQuestion;
  const hasAnyRecoveryMethod = hasRecoveryQuestion || hasRecoveryKey;

  async function handleSetupSubmit(e: FormEvent) {
    e.preventDefault();
    setLocalError(null);
    setBusy(true);
    try {
      await onSetupPin(pin, confirmPin, effectiveSetupQuestion, recoveryAnswer);
    } finally {
      setBusy(false);
    }
  }

  async function handleLoginSubmit(e: FormEvent) {
    e.preventDefault();
    setLocalError(null);
    setBusy(true);
    try {
      await onLogin(pin);
    } finally {
      setBusy(false);
    }
  }

  function openForgotPassword() {
    setLocalError(null);
    setVerifySecret('');
    setNewResetPin('');
    setConfirmResetPin('');
    setRecoveryMethod(hasRecoveryQuestion ? 'question' : 'key');
    setSubView('forgot-verify');
  }

  function returnToLogin() {
    setLocalError(null);
    setVerifySecret('');
    setNewResetPin('');
    setConfirmResetPin('');
    setSubView('login');
    onCancelRecovery();
  }

  async function handleVerifyIdentitySubmit(e: FormEvent) {
    e.preventDefault();
    setLocalError(null);
    setBusy(true);
    try {
      const err = await onVerifyRecovery(recoveryMethod, verifySecret);
      if (err) {
        setLocalError(err);
      } else {
        setVerifySecret('');
        setSubView('forgot-reset');
      }
    } finally {
      setBusy(false);
    }
  }

  async function handleResetPasswordSubmit(e: FormEvent) {
    e.preventDefault();
    setLocalError(null);
    setBusy(true);
    try {
      const err = await onResetPasswordWithRecovery(newResetPin, confirmResetPin);
      if (err) {
        setLocalError(err);
      } else {
        setPin('');
        setNewResetPin('');
        setConfirmResetPin('');
        setSubView('login');
      }
    } finally {
      setBusy(false);
    }
  }

  async function handleCopyKey(text: string) {
    try {
      await navigator.clipboard.writeText(text);
      setCopiedKey(true);
      setTimeout(() => setCopiedKey(false), 2000);
    } catch {
      setCopiedKey(false);
    }
  }

  const headerSubtitle =
    mode === 'setup'
      ? t.auth.setupSubtitle
      : mode === 'recovery-reveal'
      ? t.auth.recoveryKeyRevealNote
      : subView === 'login'
      ? t.auth.loginSubtitle
      : t.auth.recoverySubtitle;

  const headerTitle =
    mode === 'setup'
      ? t.auth.setupTitle
      : mode === 'recovery-reveal'
      ? t.auth.recoveryKeyRevealTitle
      : subView === 'login'
      ? t.auth.loginTitle
      : t.auth.recoveryTitle;

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#f4f7fc] dark:bg-[#040711] px-4 py-10 relative overflow-hidden">
      <div className="pointer-events-none absolute -top-28 -start-24 w-96 h-96 rounded-full bg-indigo-400/25 dark:bg-indigo-600/28 blur-[90px] spatial-orb-1" />
      <div className="pointer-events-none absolute -bottom-28 -end-24 w-96 h-96 rounded-full bg-cyan-300/25 dark:bg-cyan-500/22 blur-[90px] spatial-orb-2" />
      <div className="pointer-events-none absolute top-1/2 start-1/2 -translate-x-1/2 -translate-y-1/2 w-80 h-80 rounded-full bg-purple-300/20 dark:bg-purple-600/18 blur-[100px] spatial-orb-3" />

      {onToggleTheme && (
        <button
          type="button"
          onClick={onToggleTheme}
          aria-label="Toggle Theme"
          title={isDarkMode ? 'Switch to Light Mode' : 'Switch to Dark Mode'}
          className="fixed top-4 end-4 z-20 h-10 w-10 inline-flex items-center justify-center rounded-xl liquid-btn-outline cursor-pointer"
        >
          {isDarkMode ? (
            <Sun className="w-[18px] h-[18px] text-amber-400" />
          ) : (
            <Moon className="w-[18px] h-[18px] text-indigo-600" />
          )}
        </button>
      )}

      <div className="relative z-10 w-full max-w-md rounded-3xl liquid-glass-strong p-6 sm:p-8 space-y-6">
        <div className="flex flex-col items-center text-center space-y-3">
          <div className="w-20 h-20 rounded-2xl bg-gradient-to-br from-indigo-600 to-cyan-500 p-1.5 border border-white/70 dark:border-white/25 shadow-xl flex items-center justify-center overflow-hidden">
            <img
              src={logoDataUrl || '/ems-logo.png'}
              alt={academyName}
              referrerPolicy="no-referrer"
              className="w-full h-full object-contain rounded-xl"
            />
          </div>
          <div className="space-y-1">
            <h1 className="text-xl font-bold tracking-tight text-slate-900 dark:text-white">{academyName}</h1>
            <p className="text-[11px] font-semibold uppercase tracking-wider text-indigo-600 dark:text-cyan-300">
              EMS — Education Management System · v7.0
            </p>
            <p className="text-sm font-semibold text-slate-800 dark:text-slate-100 pt-1">{headerTitle}</p>
            <p className="text-xs text-slate-600 dark:text-slate-400 leading-relaxed">{headerSubtitle}</p>
          </div>
        </div>

        {mode === 'recovery-reveal' && setupRecoveryKey && (
          <div className="space-y-4">
            <div className="rounded-xl border border-amber-200 dark:border-amber-800/70 bg-amber-50 dark:bg-amber-950/30 p-4 space-y-3 text-center">
              <div className="text-xs font-semibold uppercase tracking-wider text-amber-800 dark:text-amber-300">
                One-Time Backup Recovery Key
              </div>
              <div className="py-2.5 px-3 rounded-lg bg-white dark:bg-slate-900 border border-amber-200 dark:border-amber-800 font-mono text-base font-bold tracking-widest text-slate-900 dark:text-slate-100 select-all">
                {setupRecoveryKey}
              </div>
              <button
                type="button"
                onClick={() => handleCopyKey(setupRecoveryKey)}
                className="h-9 inline-flex items-center justify-center gap-1.5 px-3.5 rounded-xl liquid-btn-outline text-xs font-semibold cursor-pointer whitespace-nowrap"
              >
                {copiedKey ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                <span>{copiedKey ? t.auth.copied : t.auth.copyKeyBtn}</span>
              </button>
            </div>

            <button
              type="button"
              onClick={onCompleteSetup}
              className="w-full h-11 px-4 rounded-xl liquid-btn-blue text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
            >
              {t.auth.recoveryKeySavedBtn}
            </button>
          </div>
        )}

        {mode === 'setup' && (
          <form onSubmit={handleSetupSubmit} className="space-y-4">
            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                {t.auth.pinLabel}
              </label>
              <div className="relative">
                <Lock className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  required
                  minLength={4}
                  value={pin}
                  onChange={(e) => setPin(e.target.value)}
                  placeholder="••••"
                  className="w-full ps-10 pe-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                {t.auth.confirmPinLabel}
              </label>
              <div className="relative">
                <ShieldCheck className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  required
                  minLength={4}
                  value={confirmPin}
                  onChange={(e) => setConfirmPin(e.target.value)}
                  placeholder="••••"
                  className="w-full ps-10 pe-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
            </div>

            <div className="pt-2 border-t border-slate-200 dark:border-slate-800 space-y-3">
              <div className="space-y-1">
                <div className="text-xs font-semibold text-slate-800 dark:text-slate-200 flex items-center gap-1.5">
                  <HelpCircle className="w-3.5 h-3.5 text-blue-600" />
                  <span>{t.auth.recoverySetupTitle}</span>
                </div>
                <p className="text-[11px] text-slate-500 dark:text-slate-400 leading-relaxed">
                  {t.auth.recoverySetupNote}
                </p>
              </div>

              <div className="space-y-1.5">
                <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                  {t.auth.securityQuestionLabel}
                </label>
                <select
                  value={selectedQuestion}
                  onChange={(e) => setSelectedQuestion(e.target.value)}
                  className="w-full px-3 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-xs focus:outline-none focus:ring-2 focus:ring-blue-600"
                >
                  {PRESET_SECURITY_QUESTIONS.map((q) => (
                    <option key={q} value={q}>
                      {q}
                    </option>
                  ))}
                  <option value="__custom__">Custom security question...</option>
                </select>
              </div>

              {isCustomQuestion && (
                <input
                  type="text"
                  required
                  minLength={5}
                  value={customQuestion}
                  onChange={(e) => setCustomQuestion(e.target.value)}
                  placeholder="Enter your custom security question"
                  className="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              )}

              <div className="space-y-1.5">
                <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                  {t.auth.securityAnswerLabel}
                </label>
                <div className="relative">
                  <input
                    type={showSetupAnswer ? 'text' : 'password'}
                    required
                    minLength={2}
                    value={recoveryAnswer}
                    onChange={(e) => setRecoveryAnswer(e.target.value)}
                    placeholder="Enter memorable answer (not case-sensitive)"
                    className="w-full ps-3.5 pe-10 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                  />
                  <button
                    type="button"
                    onClick={() => setShowSetupAnswer((v) => !v)}
                    className="absolute end-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 cursor-pointer"
                    aria-label="Toggle recovery answer visibility"
                  >
                    {showSetupAnswer ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                  </button>
                </div>
              </div>
            </div>

            {(localError || error) && (
              <p className="text-xs font-medium text-red-600 dark:text-red-400" role="alert">
                {localError || error}
              </p>
            )}

            <button
              type="submit"
              disabled={busy}
              className="w-full h-10 px-4 rounded-xl liquid-btn-blue disabled:opacity-60 text-sm font-semibold transition-all inline-flex items-center justify-center cursor-pointer"
            >
              {t.auth.createPinBtn}
            </button>
          </form>
        )}

        {mode === 'login' && subView === 'login' && (
          <form onSubmit={handleLoginSubmit} className="space-y-4">
            {successNotice && (
              <div
                role="status"
                className="rounded-xl border border-emerald-200 dark:border-emerald-800 bg-emerald-50 dark:bg-emerald-950/40 px-3.5 py-2.5 flex items-start gap-2 text-xs font-medium text-emerald-800 dark:text-emerald-300"
              >
                <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5" />
                <span>{successNotice}</span>
              </div>
            )}

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                {t.auth.pinLabel}
              </label>
              <div className="relative">
                <Lock className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  required
                  minLength={4}
                  value={pin}
                  onChange={(e) => setPin(e.target.value)}
                  placeholder="••••"
                  className="w-full h-11 ps-10 pe-4 rounded-xl liquid-input text-sm"
                />
              </div>
            </div>

            {error && (
              <p className="text-xs font-medium text-red-600 dark:text-red-400" role="alert">
                {error}
              </p>
            )}

            <button
              type="submit"
              disabled={busy}
              className="w-full h-11 px-4 rounded-xl liquid-btn-blue disabled:opacity-60 text-sm font-semibold inline-flex items-center justify-center cursor-pointer"
            >
              {t.auth.unlockBtn}
            </button>

            <div className="text-center pt-1">
              <button
                type="button"
                onClick={openForgotPassword}
                className="text-xs font-semibold text-blue-700 dark:text-blue-400 hover:underline cursor-pointer"
              >
                {t.auth.forgotPassword}
              </button>
            </div>
          </form>
        )}

        {mode === 'login' && subView === 'forgot-verify' && (
          <form onSubmit={handleVerifyIdentitySubmit} className="space-y-4">
            <div className="text-xs font-semibold text-blue-700 dark:text-blue-400">
              {t.auth.verifyIdentityStep}
            </div>

            <div className="rounded-xl bg-slate-100 dark:bg-slate-800/80 px-3.5 py-2.5 text-[11px] text-slate-600 dark:text-slate-400 leading-relaxed">
              {t.auth.offlineNotice}
            </div>

            {!hasAnyRecoveryMethod ? (
              <div className="rounded-xl border border-amber-200 dark:border-amber-800 bg-amber-50 dark:bg-amber-950/30 p-4 space-y-2 text-xs text-amber-900 dark:text-amber-200">
                <div className="font-semibold flex items-center gap-1.5">
                  <ShieldAlert className="w-4 h-4 shrink-0" />
                  <span>Recovery Method Not Configured</span>
                </div>
                <p className="leading-relaxed">{t.auth.noRecoveryConfigured}</p>
              </div>
            ) : (
              <>
                {hasRecoveryQuestion && hasRecoveryKey && (
                  <div className="liquid-tab-bar w-full grid grid-cols-2">
                    <button
                      type="button"
                      onClick={() => {
                        setRecoveryMethod('question');
                        setVerifySecret('');
                        setLocalError(null);
                      }}
                      className={`h-9 px-3 rounded-xl text-xs font-semibold cursor-pointer transition-all inline-flex items-center justify-center whitespace-nowrap ${
                        recoveryMethod === 'question'
                          ? 'liquid-pill-active'
                          : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                      }`}
                    >
                      {t.auth.securityQuestionOption}
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setRecoveryMethod('key');
                        setVerifySecret('');
                        setLocalError(null);
                      }}
                      className={`h-9 px-3 rounded-xl text-xs font-semibold cursor-pointer transition-all inline-flex items-center justify-center whitespace-nowrap ${
                        recoveryMethod === 'key'
                          ? 'liquid-pill-active'
                          : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                      }`}
                    >
                      {t.auth.recoveryKeyOption}
                    </button>
                  </div>
                )}

                {recoveryMethod === 'question' && hasRecoveryQuestion ? (
                  <div className="space-y-3">
                    <div className="rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800/60 p-3 space-y-1">
                      <div className="text-[11px] font-medium text-slate-500 dark:text-slate-400">
                        {t.auth.securityQuestionLabel}
                      </div>
                      <div className="text-xs font-semibold text-slate-800 dark:text-slate-200">
                        {recoveryQuestion}
                      </div>
                    </div>
                    <div className="space-y-1.5">
                      <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                        {t.auth.securityAnswerLabel}
                      </label>
                      <input
                        type="password"
                        required
                        value={verifySecret}
                        onChange={(e) => setVerifySecret(e.target.value)}
                        placeholder="Enter your recovery answer"
                        className="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                      />
                    </div>
                  </div>
                ) : (
                  <div className="space-y-1.5">
                    <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                      {t.auth.recoveryKeyLabel}
                    </label>
                    <div className="relative">
                      <KeyRound className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
                      <input
                        type="text"
                        required
                        value={verifySecret}
                        onChange={(e) => setVerifySecret(e.target.value.toUpperCase())}
                        placeholder="EMS-XXXX-XXXX-XXXX"
                        className="w-full ps-10 pe-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 font-mono text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                      />
                    </div>
                  </div>
                )}

                {localError && (
                  <p className="text-xs font-medium text-red-600 dark:text-red-400" role="alert">
                    {localError}
                  </p>
                )}

                <button
                  type="submit"
                  disabled={busy}
                  className="w-full h-10 px-4 rounded-xl liquid-btn-blue disabled:opacity-60 text-sm font-semibold transition-all inline-flex items-center justify-center cursor-pointer"
                >
                  {t.auth.verifyIdentityBtn}
                </button>
              </>
            )}

            <button
              type="button"
              onClick={returnToLogin}
              className="w-full h-9 inline-flex items-center justify-center gap-1.5 rounded-xl liquid-btn-outline text-xs font-semibold transition-colors cursor-pointer"
            >
              <ArrowLeft className="w-3.5 h-3.5" />
              <span>{t.auth.backToLogin}</span>
            </button>
          </form>
        )}

        {mode === 'login' && subView === 'forgot-reset' && (
          <form onSubmit={handleResetPasswordSubmit} className="space-y-4">
            <div className="rounded-xl border border-emerald-200 dark:border-emerald-800 bg-emerald-50 dark:bg-emerald-950/30 px-3.5 py-2.5 flex items-center gap-2 text-xs font-semibold text-emerald-800 dark:text-emerald-300">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>{t.auth.resetPasswordStep}</span>
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                {t.auth.newPinLabel}
              </label>
              <div className="relative">
                <Lock className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  required
                  minLength={4}
                  value={newResetPin}
                  onChange={(e) => setNewResetPin(e.target.value)}
                  placeholder="••••"
                  className="w-full ps-10 pe-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300">
                {t.auth.confirmNewPinLabel}
              </label>
              <div className="relative">
                <ShieldCheck className="w-4 h-4 text-slate-400 absolute start-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  required
                  minLength={4}
                  value={confirmResetPin}
                  onChange={(e) => setConfirmResetPin(e.target.value)}
                  placeholder="••••"
                  className="w-full ps-10 pe-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
            </div>

            {localError && (
              <p className="text-xs font-medium text-red-600 dark:text-red-400" role="alert">
                {localError}
              </p>
            )}

            <button
              type="submit"
              disabled={busy}
              className="w-full h-10 px-4 rounded-xl liquid-btn-blue disabled:opacity-60 text-sm font-semibold transition-all inline-flex items-center justify-center cursor-pointer"
            >
              {t.auth.resetPasswordBtn}
            </button>

            <button
              type="button"
              onClick={returnToLogin}
              className="w-full h-9 inline-flex items-center justify-center gap-1.5 rounded-xl liquid-btn-outline text-xs font-semibold transition-colors cursor-pointer"
            >
              <ArrowLeft className="w-3.5 h-3.5" />
              <span>{t.auth.backToLogin}</span>
            </button>
          </form>
        )}
      </div>
    </div>
  );
}
