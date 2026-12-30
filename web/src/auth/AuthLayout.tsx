import { useEffect, useState, type ReactNode } from 'react';
import { Logo } from '../components/Logo';
import { languages, useI18n, type Language } from '../i18n';

const slides = [1, 2, 3, 4, 5].map((n) => `/login${n}.png`);

export function LanguageSelect() {
  const { language, setLanguage, t } = useI18n();
  return (
    <select aria-label={t('settings.language')} value={language} onChange={(e) => setLanguage(e.target.value as Language)}>
      {Object.entries(languages).map(([code, name]) => (
        <option key={code} value={code}>{name}</option>
      ))}
    </select>
  );
}

function Slider() {
  const [current, setCurrent] = useState(0);
  useEffect(() => {
    const timer = setInterval(() => setCurrent((i) => (i + 1) % slides.length), 3000);
    return () => clearInterval(timer);
  }, []);
  return (
    <div className="slider">
      <img src={slides[current]} alt="" />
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
        <div className="auth-content">
          <h1>{title}</h1>
          {hint && <p className="muted">{hint}</p>}
          {children}
        </div>
      </main>
      <Slider />
    </div>
  );
}
