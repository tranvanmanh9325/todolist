import { expect, it } from 'vitest';
import { matchLanguage } from '.';

it('picks the first supported language of the reader', () => {
  expect(matchLanguage(['fr-FR', 'vi-VN', 'en-US'])).toBe('vi');
  expect(matchLanguage(['ko'])).toBe('ko');
  expect(matchLanguage(['ja-JP'])).toBe('ja');
  expect(matchLanguage(['zh-CN'])).toBe('zh');
});

it('falls back to English', () => {
  expect(matchLanguage([])).toBe('en');
  expect(matchLanguage(['fr-FR', 'de'])).toBe('en');
  expect(matchLanguage(['zh-TW'])).toBe('en');
  expect(matchLanguage(['not a locale!'])).toBe('en');
});
