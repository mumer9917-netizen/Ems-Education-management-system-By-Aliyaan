import {
  generateRecoveryCode,
  generateSalt,
  hashSecret,
  normalizeRecoveryAnswer,
  normalizeRecoveryCode,
  verifySecret,
} from './crypto';
import { AcademySettings } from '../types/academy';

export type RecoveryMethod = 'question' | 'key';

export const PRESET_SECURITY_QUESTIONS = [
  'What is the name of the city where your institution was founded?',
  'What was the name of your first school or teacher?',
  'What is your favorite childhood book or subject?',
  'What is the middle name of your oldest sibling?',
  'What was the model of your first mobile phone?',
] as const;

export const RECOVERY_MAX_ATTEMPTS = 5;
export const RECOVERY_LOCKOUT_MS = 30_000;

export interface RecoveryRateLimitState {
  failedAttempts: number;
  lockoutUntilMs: number;
}

export function createInitialRateLimitState(): RecoveryRateLimitState {
  return { failedAttempts: 0, lockoutUntilMs: 0 };
}

export function getRateLimitRemainingSeconds(state: RecoveryRateLimitState, nowMs = Date.now()): number {
  if (state.lockoutUntilMs <= nowMs) return 0;
  return Math.ceil((state.lockoutUntilMs - nowMs) / 1000);
}

export function recordRecoveryFailure(
  state: RecoveryRateLimitState,
  nowMs = Date.now()
): RecoveryRateLimitState {
  const activeLockout = state.lockoutUntilMs > nowMs;
  if (activeLockout) return state;
  const baseCount = state.lockoutUntilMs > 0 && state.lockoutUntilMs <= nowMs ? 0 : state.failedAttempts;
  const nextCount = baseCount + 1;
  if (nextCount >= RECOVERY_MAX_ATTEMPTS) {
    return {
      failedAttempts: nextCount,
      lockoutUntilMs: nowMs + RECOVERY_LOCKOUT_MS,
    };
  }
  return {
    failedAttempts: nextCount,
    lockoutUntilMs: 0,
  };
}

export function validatePasswordInput(pin: string, confirmPin: string): string | null {
  if (!pin || pin.trim().length === 0) {
    return 'PIN / Password cannot be empty or spaces only.';
  }
  if (pin.length < 4) {
    return 'PIN / Password must be at least 4 characters.';
  }
  if (pin !== confirmPin) {
    return 'Password confirmation does not match.';
  }
  return null;
}

export function validateRecoveryQuestionInput(question: string, answer: string): string | null {
  if (question.trim().length < 5) {
    return 'Please select or enter a clear security question (at least 5 characters).';
  }
  if (normalizeRecoveryAnswer(answer).length < 2) {
    return 'Recovery answer must be at least 2 characters.';
  }
  return null;
}

export async function createRecoveryQuestionCredentials(
  question: string,
  answer: string
): Promise<{
  recoveryQuestion: string;
  recoveryAnswerHash: string;
  recoveryAnswerSalt: string;
}> {
  const salt = generateSalt();
  const normalized = normalizeRecoveryAnswer(answer);
  const hash = await hashSecret(normalized, salt);
  return {
    recoveryQuestion: question.trim(),
    recoveryAnswerHash: hash,
    recoveryAnswerSalt: salt,
  };
}

export async function createRecoveryKeyCredentials(): Promise<{
  plainCode: string;
  recoveryKeyHash: string;
  recoveryKeySalt: string;
}> {
  const plainCode = generateRecoveryCode();
  const salt = generateSalt();
  const normalized = normalizeRecoveryCode(plainCode);
  const hash = await hashSecret(normalized, salt);
  return {
    plainCode,
    recoveryKeyHash: hash,
    recoveryKeySalt: salt,
  };
}

export function hasConfiguredRecoveryQuestion(settings: Pick<AcademySettings, 'recoveryQuestion' | 'recoveryAnswerHash' | 'recoveryAnswerSalt'>): boolean {
  return Boolean(
    settings.recoveryQuestion?.trim() &&
      settings.recoveryAnswerHash &&
      settings.recoveryAnswerSalt
  );
}

export function hasConfiguredRecoveryKey(settings: Pick<AcademySettings, 'recoveryKeyHash' | 'recoveryKeySalt'>): boolean {
  return Boolean(settings.recoveryKeyHash && settings.recoveryKeySalt);
}

export async function verifyRecoveryProof(
  settings: Pick<
    AcademySettings,
    'recoveryQuestion' | 'recoveryAnswerHash' | 'recoveryAnswerSalt' | 'recoveryKeyHash' | 'recoveryKeySalt'
  >,
  method: RecoveryMethod,
  secret: string
): Promise<boolean> {
  if (method === 'question') {
    if (!hasConfiguredRecoveryQuestion(settings)) return false;
    const normalized = normalizeRecoveryAnswer(secret);
    if (!normalized) return false;
    return verifySecret(normalized, settings.recoveryAnswerSalt!, settings.recoveryAnswerHash!);
  }
  if (!hasConfiguredRecoveryKey(settings)) return false;
  const normalizedCode = normalizeRecoveryCode(secret);
  if (!normalizedCode) return false;
  return verifySecret(normalizedCode, settings.recoveryKeySalt!, settings.recoveryKeyHash!);
}
