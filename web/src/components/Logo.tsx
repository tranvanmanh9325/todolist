import { useI18n } from '../i18n';

export function Logo() {
  const { t } = useI18n();
  return (
    <div className="logo">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
        <rect x="3" y="3" width="18" height="18" rx="2" />
        <path d="M9 12l2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
      <span>{t('app.name')}</span>
    </div>
  );
}
