import { useState } from 'react';
import { api } from '../../api/client';
import type { User } from '../../api/types';
import { useAuth } from '../../auth/AuthContext';
import { LanguageSelect } from '../../auth/AuthLayout';
import { Field, PASSWORD_PATTERN, useSubmit } from '../../auth/fields';
import { useToast } from '../../components/Toast';
import { useConfirm } from '../../components/ui/Confirm';
import { errorKey, useI18n } from '../../i18n';

export function SettingsPage() {
  const { t } = useI18n();
  const toast = useToast();
  const confirm = useConfirm();
  const { user, setUser, clear } = useAuth();
  const [permission, setPermission] = useState(() => ('Notification' in window ? Notification.permission : 'denied'));

  const profile = useSubmit(async (data) => {
    setUser(await api<User>('/me', 'PATCH', { name: data.get('name') }));
    toast(t('common.saved'));
  });
  const password = useSubmit(async (data) => {
    await api('/me/password', 'PUT', Object.fromEntries(data));
    toast(t('auth.passwordChanged'));
    clear();
  });

  async function deleteAccount() {
    if (!await confirm({ message: t('settings.deleteConfirm'), action: t('settings.deleteAccount') })) return;
    try {
      await api('/me', 'DELETE');
      clear();
    } catch (error) {
      toast(t(errorKey(error)), 'error');
    }
  }

  return (
    <section className="page settings">
      <header><h1>{t('nav.settings')}</h1></header>

      <div className="card">
        <h2>{t('settings.profile')}</h2>
        <form onSubmit={profile.onSubmit}>
          <Field label={t('auth.name')} name="name" defaultValue={user?.name} maxLength={100} />
          <p className="muted">{user?.email}</p>
          {profile.error && <p className="error" role="alert">{profile.error}</p>}
          <button className="primary" disabled={profile.busy}>{t('common.save')}</button>
        </form>
      </div>

      <div className="card">
        <h2>{t('settings.language')}</h2>
        <LanguageSelect />
      </div>

      <div className="card">
        <h2>{t('settings.notifications')}</h2>
        <p className="muted">{t('settings.notificationsHint')}</p>
        <button type="button" disabled={permission !== 'default'} onClick={() => void Notification.requestPermission().then(setPermission)}>
          {t(permission === 'granted' ? 'settings.enabled' : 'settings.enable')}
        </button>
      </div>

      <div className="card">
        <h2>{t('auth.changePassword')}</h2>
        <form onSubmit={password.onSubmit}>
          {user?.hasPassword && <Field label={t('auth.currentPassword')} name="currentPassword" type="password" autoComplete="current-password" />}
          <Field label={t('auth.newPassword')} name="newPassword" type="password" autoComplete="new-password" pattern={PASSWORD_PATTERN} patternMessage={t('auth.passwordHint')} />
          {password.error && <p className="error" role="alert">{password.error}</p>}
          <button className="primary" disabled={password.busy}>{t('auth.changePassword')}</button>
        </form>
      </div>

      <div className="card">
        <h2>{t('settings.deleteAccount')}</h2>
        <button type="button" className="danger" onClick={() => void deleteAccount()}>{t('settings.deleteAccount')}</button>
      </div>
    </section>
  );
}
