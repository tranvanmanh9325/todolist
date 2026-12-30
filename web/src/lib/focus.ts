import { isoDate, parseDate } from './dates';

export const DEFAULT_FOCUS_MINUTES = 25;
export const BREAK_MINUTES = 5;

export interface Timer {
  userId: number;
  taskId: number | null;
  title: string;
  phase: 'focus' | 'break';
  totalMs: number;
  /** Set while running; an absolute time keeps the timer right after a reload or a sleeping tab. */
  endsAt: number | null;
  /** Time left while paused. */
  leftMs: number;
}

export function startTimer(timer: Pick<Timer, 'userId' | 'taskId' | 'title' | 'phase'>, minutes: number, now: number): Timer {
  const totalMs = minutes * 60_000;
  return { ...timer, totalMs, endsAt: now + totalMs, leftMs: totalMs };
}

export const timeLeft = (timer: Timer, now: number) => Math.max(0, timer.endsAt === null ? timer.leftMs : timer.endsAt - now);

export const pause = (timer: Timer, now: number): Timer => ({ ...timer, leftMs: timeLeft(timer, now), endsAt: null });

export const resume = (timer: Timer, now: number): Timer => ({ ...timer, endsAt: now + timer.leftMs });

/** Whole minutes actually spent, which is what gets recorded. */
export const spentMinutes = (timer: Timer, now: number) => Math.floor((timer.totalMs - timeLeft(timer, now)) / 60_000);

/** 04:59, or 1:04:59 from an hour up. */
export function clock(ms: number): string {
  const seconds = Math.ceil(ms / 1000);
  const hours = Math.floor(seconds / 3600);
  const rest = [Math.floor(seconds / 60) % 60, seconds % 60].map((n) => String(n).padStart(2, '0')).join(':');
  return hours ? `${hours}:${rest}` : rest;
}

/**
 * How far off a deadline is, in the reader's language: "in 3 days", "2 hours ago".
 * Today's tasks without a time have nothing to count, so they get null.
 */
export function countdown(dueDate: string, dueTime: string | null, locale: string, now = new Date()): string | null {
  const format = new Intl.RelativeTimeFormat(locale, { numeric: 'always' });
  if (!dueTime) {
    if (dueDate === isoDate(now)) return null;
    const days = Math.round((parseDate(dueDate).getTime() - parseDate(isoDate(now)).getTime()) / 86_400_000);
    return format.format(days, 'day');
  }
  const due = parseDate(dueDate);
  const [hours = 0, minutes = 0] = dueTime.split(':').map(Number);
  due.setHours(hours, minutes);
  const left = Math.round((due.getTime() - now.getTime()) / 60_000);
  if (Math.abs(left) < 60) return format.format(left, 'minute');
  if (Math.abs(left) < 48 * 60) return format.format(Math.trunc(left / 60), 'hour');
  return format.format(Math.trunc(left / 1440), 'day');
}
