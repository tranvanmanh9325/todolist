import type { Task } from '../../api/types';
import { isoDate } from '../../lib/dates';

export type ViewId = 'inbox' | 'today' | 'upcoming' | 'search' | 'completed' | 'archive' | 'project';

const byDue = (a: Task, b: Task) =>
  (a.dueDate ?? '9999').localeCompare(b.dueDate ?? '9999') ||
  (a.dueTime ?? '99').localeCompare(b.dueTime ?? '99') ||
  a.priority - b.priority ||
  a.id - b.id;

export function selectTasks(tasks: Task[], view: ViewId, options: { projectId?: number; query?: string; today?: string } = {}): Task[] {
  const today = options.today ?? isoDate();
  const open = tasks.filter((task) => !task.completedAt);
  switch (view) {
    case 'inbox':
      return open.filter((task) => task.projectId === null).sort(byDue);
    case 'project':
      return open.filter((task) => task.projectId === options.projectId).sort(byDue);
    case 'today':
      return open.filter((task) => task.dueDate !== null && task.dueDate <= today).sort(byDue);
    case 'upcoming':
      return open.filter((task) => task.dueDate !== null && task.dueDate > today).sort(byDue);
    case 'search': {
      const needle = (options.query ?? '').trim().toLocaleLowerCase();
      if (!needle) return [];
      return tasks
        .filter((task) => `${task.title}\n${task.description ?? ''}`.toLocaleLowerCase().includes(needle))
        .sort(byDue);
    }
    case 'completed':
      return tasks
        .filter((task) => task.completedAt)
        .sort((a, b) => (b.completedAt ?? '').localeCompare(a.completedAt ?? ''));
    case 'archive':
      return tasks;
  }
}
