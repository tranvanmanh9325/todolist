import { useCallback, useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { api } from '../api/client';
import { useToast } from '../components/Toast';
import { errorKey, useI18n } from '../i18n';
import { useAuth } from './AuthContext';
import { AuthLayout } from './AuthLayout';
import { Field, MismatchError, PASSWORD_PATTERN, useSubmit } from './fields';
import { GoogleButton } from './GoogleButton';

function Google() {
  const { signIn } = useAuth();
  const { t } = useI18n();
  const toast = useToast();
  const onCredential = useCallback(
    (idToken: string) => {
      signIn('google', { idToken }).catch((error) => toast(t(errorKey(error)), 'error'));
    },
    [signIn, t, toast],
  );
  return <GoogleButton onCredential={onCredential} />;
}

export function LoginPage() {
  const { t } = useI18n();
  const { signIn } = useAuth();
  const { busy, error, onSubmit } = useSubmit((data) => signIn('login', Object.fromEntries(data)));
  return (
    <AuthLayout title={t('auth.welcome')} hint={t('auth.welcomeHint')}>
      <form onSubmit={onSubmit}>
        <Field label={t('auth.email')} name="email" type="email" autoComplete="email" />
        <Field label={t('auth.password')} name="password" type="password" autoComplete="current-password" maxLength={72} />
        <Link className="align-end" to="/forgot-password">{t('auth.forgot')}</Link>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="primary" disabled={busy}>{t('auth.signIn')}</button>
      </form>
      <Google />
      <p>{t('auth.noAccount')} <Link to="/register">{t('auth.signUp')}</Link></p>
    </AuthLayout>
  );
}

export function RegisterPage() {
  const { t } = useI18n();
  const { signIn } = useAuth();
  const { busy, error, onSubmit } = useSubmit(async (data) => {
    const { name, email, password, confirm } = Object.fromEntries(data);
    if (password !== confirm) throw new MismatchError();
    await signIn('register', { name, email, password });
  });
  return (
    <AuthLayout title={t('auth.create')}>
      <form onSubmit={onSubmit}>
        <Field label={t('auth.name')} name="name" autoComplete="name" maxLength={100} />
        <Field label={t('auth.email')} name="email" type="email" autoComplete="email" />
        <Field label={t('auth.password')} name="password" type="password" autoComplete="new-password" pattern={PASSWORD_PATTERN} patternMessage={t('auth.passwordHint')} />
        <Field label={t('auth.confirm')} name="confirm" type="password" autoComplete="new-password" />
        <p className="muted small">{t('auth.passwordHint')}</p>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="primary" disabled={busy}>{t('auth.signUp')}</button>
      </form>
      <Google />
      <p>{t('auth.haveAccount')} <Link to="/login">{t('auth.signIn')}</Link></p>
    </AuthLayout>
  );
}

/** One page, three steps: the reset token stays in memory and never appears in the URL. */
export function ForgotPasswordPage() {
  const { t } = useI18n();
  const toast = useToast();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [resetToken, setResetToken] = useState('');
  const step = resetToken ? 'password' : email ? 'code' : 'email';

  const { busy, error, onSubmit } = useSubmit(async (data) => {
    if (step === 'email') {
      const value = String(data.get('email'));
      await api('/auth/password/forgot', 'POST', { email: value });
      setEmail(value);
    } else if (step === 'code') {
      const result = await api<{ resetToken: string }>('/auth/password/verify', 'POST', { email, code: data.get('code') });
      setResetToken(result.resetToken);
    } else {
      if (data.get('password') !== data.get('confirm')) throw new MismatchError();
      await api('/auth/password/reset', 'POST', { resetToken, password: data.get('password') });
      toast(t('auth.passwordChanged'));
      navigate('/login');
    }
  });

  return (
    <AuthLayout title={t('auth.forgot')} hint={step === 'code' ? t('auth.codeSent') : undefined}>
      <form key={step} onSubmit={onSubmit}>
        {step === 'email' && <Field label={t('auth.email')} name="email" type="email" autoComplete="email" />}
        {step === 'code' && <Field label={t('auth.code')} name="code" inputMode="numeric" autoComplete="one-time-code" pattern="[0-9]{6}" maxLength={6} patternMessage={t('validation.code')} />}
        {step === 'password' && (
          <>
            <Field label={t('auth.newPassword')} name="password" type="password" autoComplete="new-password" pattern={PASSWORD_PATTERN} patternMessage={t('auth.passwordHint')} />
            <Field label={t('auth.confirm')} name="confirm" type="password" autoComplete="new-password" />
          </>
        )}
        {error && <p className="error" role="alert">{error}</p>}
        <button className="primary" disabled={busy}>
          {t(step === 'email' ? 'auth.sendCode' : step === 'code' ? 'auth.verify' : 'auth.changePassword')}
        </button>
        {step === 'code' && (
          <button type="button" className="link" onClick={() => void api('/auth/password/forgot', 'POST', { email }).then(() => toast(t('auth.codeSent')), (e) => toast(t(errorKey(e)), 'error'))}>
            {t('auth.resend')}
          </button>
        )}
      </form>
      <p><Link to="/login">{t('auth.back')}</Link></p>
    </AuthLayout>
  );
}
