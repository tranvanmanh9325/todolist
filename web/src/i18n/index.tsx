import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { ApiError } from '../api/client';
import { en, type MessageKey } from './en';
import { ja } from './ja';
import { ko } from './ko';
import { vi } from './vi';
import { zh } from './zh';

const dictionaries = { en, vi, zh, ko, ja };
export type Language = keyof typeof dictionaries;
export const languages: Record<Language, string> = { en: 'English', vi: 'Tiếng Việt', zh: '中文', ko: '한국어', ja: '日本語' };

const isLanguage = (value: string): value is Language => value in dictionaries;

function initialLanguage(): Language {
  const candidates = [localStorage.getItem('language') ?? '', ...navigator.languages.map((l) => l.slice(0, 2))];
  return candidates.find(isLanguage) ?? 'en';
}

export function errorKey(error: unknown): MessageKey {
  const key = `error.${error instanceof ApiError ? error.code : 'UNKNOWN'}`;
  return key in en ? (key as MessageKey) : 'error.UNKNOWN';
}

interface I18n {
  language: Language;
  setLanguage: (language: Language) => void;
  t: (key: MessageKey, values?: Record<string, string | number>) => string;
}

const Context = createContext<I18n | null>(null);

export function I18nProvider({ children }: { children: ReactNode }) {
  const [language, setLanguage] = useState<Language>(initialLanguage);
  useEffect(() => {
    document.documentElement.lang = language;
    localStorage.setItem('language', language);
  }, [language]);
  const t = useCallback<I18n['t']>(
    (key, values) => dictionaries[language][key].replace(/\{(\w+)\}/g, (_, name) => String(values?.[name] ?? '')),
    [language],
  );
  const value = useMemo(() => ({ language, setLanguage, t }), [language, t]);
  return <Context value={value}>{children}</Context>;
}

export function useI18n(): I18n {
  const context = useContext(Context);
  if (!context) throw new Error('I18nProvider is missing');
  return context;
}
