import { useEffect, useState, type ReactNode } from 'react';
import { Logo } from '../components/Logo';
import { Select } from '../components/ui/Select';
import { languages, useI18n, type Preference } from '../i18n';

const slides = [1, 2, 3, 4, 5].map((n) => `/login${n}.png`);

export function LanguageSelect() {
  const { preference, setPreference, t } = useI18n();
  return (
    <Select<Preference> label={t('settings.language')} hideLabel value={preference} onChange={setPreference}
      options={[
        { id: 'auto', label: t('settings.languageAuto') },
        ...(Object.entries(languages) as [Preference, string][]).map(([id, label]) => ({ id, label })),
      ]} />
  );
}

function Slider() {
  const [current, setCurrent] = useState(0);
  useEffect(() => {
    const timer = setInterval(() => setCurrent((i) => (i + 1) % slides.length), 3000);
    return () => clearInterval(timer);
  }, []);
  return (
    <div className="slider tilt">
      <div className="stage glass spot">
        <img src={slides[current]} alt="" />
      </div>
      <div className="dots">
        {slides.map((slide, i) => (
          <button key={slide} type="button" aria-label={`${i + 1}`} aria-current={i === current} onClick={() => setCurrent(i)} />
        ))}
      </div>
    </div>
  );
}

export function AuthLayout({ title, hint, children }: { title: string; hint?: string; children: ReactNode }) {
  return (
    <div className="auth">
      <main className="auth-panel">
        <header>
          <Logo />
          <LanguageSelect />
        </header>
        <div className="auth-content glass spot">
          <h1>{title}</h1>
          {hint && <p className="muted">{hint}</p>}
          {children}
        </div>
      </main>
      <Slider />
    </div>
  );
}
