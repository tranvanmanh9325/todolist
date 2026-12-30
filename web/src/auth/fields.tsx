import { useState, type FormEvent } from 'react';
import { FieldError, Input, Label, TextField, type TextFieldProps } from 'react-aria-components';
import { errorKey, useI18n } from '../i18n';

type FieldProps = Pick<TextFieldProps, 'name' | 'type' | 'autoComplete' | 'maxLength' | 'pattern' | 'inputMode' | 'defaultValue'> & {
  label: string;
  /** Shown when the value does not match `pattern`. */
  patternMessage?: string;
};

/** A required text input that reports problems inline, in the app's language, instead of in browser bubbles. */
export function Field({ label, patternMessage, ...field }: FieldProps) {
  const { t } = useI18n();
  return (
    <TextField className="field" isRequired {...field}>
      <Label>{label}</Label>
      <Input />
      <FieldError className="error small">
        {({ validationDetails, validationErrors }) => {
          if (validationDetails.valueMissing) return t('validation.required');
          if (validationDetails.typeMismatch) return t('validation.email');
          if (validationDetails.patternMismatch) return patternMessage;
          return validationErrors.join(' ');
        }}
      </FieldError>
    </TextField>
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
