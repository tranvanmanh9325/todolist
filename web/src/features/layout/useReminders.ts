import { useEffect } from 'react';
import { useTasks } from '../../api/hooks';
import { reminderAt } from '../../lib/dates';

const WINDOW_MS = 24 * 60 * 60 * 1000;

/** Schedules browser notifications for reminders due in the next 24 hours, while a tab is open. */
export function useReminders() {
  const { data } = useTasks();
  useEffect(() => {
    if (!('Notification' in window) || Notification.permission !== 'granted') return;
    const timers = (data ?? []).flatMap((task) => {
      const at = task.completedAt ? null : reminderAt(task);
      const delay = at ? at.getTime() - Date.now() : -1;
      if (delay < 0 || delay > WINDOW_MS) return [];
      return [setTimeout(() => new Notification(task.title, { body: task.description ?? undefined, tag: `task-${task.id}` }), delay)];
    });
    return () => timers.forEach(clearTimeout);
  }, [data]);
}
