import { useState, type FormEvent, type InputHTMLAttributes } from 'react';
import { errorKey, useI18n } from '../i18n';

export function Field({ label, ...input }: InputHTMLAttributes<HTMLInputElement> & { label: string }) {
  return (
    <label className="field">
      <span>{label}</span>
      <input required {...input} />
    </label>
  );
}

export const PASSWORD_PATTERN = '(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,72}';

/** Submit state shared by the account forms: busy flag plus a translated error message. */
export function useSubmit(action: (data: FormData) => Promise<void>) {
  const { t } = useI18n();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    setBusy(true);
    setError('');
    try {
      await action(data);
    } catch (failure) {
      setError(failure instanceof MismatchError ? t('auth.mismatch') : t(errorKey(failure)));
    } finally {
      setBusy(false);
    }
  }
  return { busy, error, onSubmit };
}

export class MismatchError extends Error {}
