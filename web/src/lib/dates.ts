import type { Task } from '../api/types';

/** Calendar date in the user's own time zone as yyyy-MM-dd; sorts and compares as a string. */
export function isoDate(date = new Date()): string {
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

export function addDays(days: number, from = new Date()): string {
  const date = new Date(from);
  date.setDate(date.getDate() + days);
  return isoDate(date);
}

export function parseDate(iso: string): Date {
  const [year = 0, month = 1, day = 1] = iso.split('-').map(Number);
  return new Date(year, month - 1, day);
}

export type DueTone = 'overdue' | 'today' | 'tomorrow' | 'upcoming';

export function dueTone(dueDate: string, now = new Date()): DueTone {
  if (dueDate < isoDate(now)) return 'overdue';
  if (dueDate === isoDate(now)) return 'today';
  return dueDate === addDays(1, now) ? 'tomorrow' : 'upcoming';
}

export function reminderAt(task: Task): Date | null {
  if (!task.dueDate || !task.dueTime || task.reminderMinutes == null) return null;
  const date = parseDate(task.dueDate);
  const [hours = 0, minutes = 0] = task.dueTime.split(':').map(Number);
  date.setHours(hours, minutes - task.reminderMinutes, 0, 0);
  return date;
}
