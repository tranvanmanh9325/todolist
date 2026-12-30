import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { I18nProvider as AriaI18nProvider } from 'react-aria-components';
import { ApiError } from '../api/client';
import { en, type MessageKey } from './en';
import { ja } from './ja';
import { ko } from './ko';
import { vi } from './vi';
import { zh } from './zh';

const dictionaries = { en, vi, zh, ko, ja };
export type Language = keyof typeof dictionaries;
export const languages: Record<Language, string> = { en: 'English', vi: 'Tiếng Việt', zh: '中文', ko: '한국어', ja: '日本語' };

const isLanguage = (value: string): value is Language => Object.hasOwn(dictionaries, value);

/** Locale for dates and numbers: the reader's own regional variant of the language when they list one. */
const fallbackLocales: Record<Language, string> = { en: 'en-US', vi: 'vi-VN', zh: 'zh-CN', ko: 'ko-KR', ja: 'ja-JP' };
export function formattingLocale(language: Language, locales: readonly string[]): string {
  return locales.find((tag) => tag.includes('-') && matchLanguage([tag]) === language && tag.startsWith(language)) ?? fallbackLocales[language];
}

/** 'auto' follows the browser; anything else is the user's explicit choice. */
export type Preference = Language | 'auto';
const STORAGE_KEY = 'language-preference';

/** The first of the reader's languages that we ship, else English. */
export function matchLanguage(locales: readonly string[]): Language {
  for (const tag of locales) {
    let locale: Intl.Locale;
    try {
      locale = new Intl.Locale(tag).maximize();
    } catch {
      continue;
    }
    // Our Chinese is Simplified. Android and iOS do not offer it to Traditional readers either.
    if (locale.language === 'zh' && locale.script !== 'Hans') continue;
    if (isLanguage(locale.language)) return locale.language;
  }
  return 'en';
}

function storedPreference(): Preference {
  const value = localStorage.getItem(STORAGE_KEY) ?? '';
  return isLanguage(value) ? value : 'auto';
}

export function errorKey(error: unknown): MessageKey {
  const key = `error.${error instanceof ApiError ? error.code : 'UNKNOWN'}`;
  return key in en ? (key as MessageKey) : 'error.UNKNOWN';
}

interface I18n {
  language: Language;
  preference: Preference;
  setPreference: (preference: Preference) => void;
  t: (key: MessageKey, values?: Record<string, string | number>) => string;
}

const Context = createContext<I18n | null>(null);

export function I18nProvider({ children }: { children: ReactNode }) {
  const [preference, setChoice] = useState<Preference>(storedPreference);
  const [detected, setDetected] = useState<Language>(() => matchLanguage(navigator.languages));
  const language = preference === 'auto' ? detected : preference;

  useEffect(() => {
    const update = () => setDetected(matchLanguage(navigator.languages));
    window.addEventListener('languagechange', update);
    return () => window.removeEventListener('languagechange', update);
  }, []);
  // Only an explicit choice is stored, so 'auto' keeps tracking the browser.
  const setPreference = useCallback((next: Preference) => {
    if (next === 'auto') localStorage.removeItem(STORAGE_KEY);
    else localStorage.setItem(STORAGE_KEY, next);
    setChoice(next);
  }, []);
  useEffect(() => {
    document.documentElement.lang = language;
    document.title = dictionaries[language]['app.name'];
  }, [language]);
  const t = useCallback<I18n['t']>(
    (key, values) => dictionaries[language][key].replace(/\{(\w+)\}/g, (_, name) => String(values?.[name] ?? '')),
    [language],
  );
  const value = useMemo(() => ({ language, preference, setPreference, t }), [language, preference, setPreference, t]);
  return (
    <Context value={value}>
      <AriaI18nProvider locale={formattingLocale(language, navigator.languages)}>{children}</AriaI18nProvider>
    </Context>
  );
}

export function useI18n(): I18n {
  const context = useContext(Context);
  if (!context) throw new Error('I18nProvider is missing');
  return context;
}
