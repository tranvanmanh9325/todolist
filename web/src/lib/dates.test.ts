import { describe, expect, it } from 'vitest';
import type { Task } from '../api/types';
import { selectTasks } from '../features/tasks/views';
import { dueTone, reminderAt } from './dates';

const task = (patch: Partial<Task>): Task => ({
  id: 1, title: 'Task', description: null, projectId: null, priority: 4, dueDate: null, dueTime: null,
  durationMinutes: null, repeatRule: 'NONE', reminderMinutes: null, completedAt: null, archivedAt: null,
  createdAt: '', updatedAt: '', ...patch,
});

describe('dates', () => {
  const now = new Date(2026, 11, 31, 12);

  it('classifies due dates across a year boundary', () => {
    expect(dueTone('2026-12-30', now)).toBe('overdue');
    expect(dueTone('2026-12-31', now)).toBe('today');
    expect(dueTone('2027-01-01', now)).toBe('tomorrow');
    expect(dueTone('2027-01-02', now)).toBe('upcoming');
  });

  it('subtracts the reminder offset, even past midnight', () => {
    const at = reminderAt(task({ dueDate: '2027-01-01', dueTime: '00:10:00', reminderMinutes: 30 }));
    expect(at).toEqual(new Date(2026, 11, 31, 23, 40));
    expect(reminderAt(task({ dueDate: '2027-01-01' }))).toBeNull();
  });
});

describe('selectTasks', () => {
  const tasks = [
    task({ id: 1, dueDate: '2026-12-30' }),
    task({ id: 2, dueDate: '2026-12-31', projectId: 7 }),
    task({ id: 3, dueDate: '2027-01-05' }),
    task({ id: 4, title: 'Buy MILK', completedAt: '2026-12-31T00:00:00Z' }),
  ];
  const ids = (list: Task[]) => list.map((t) => t.id);
  const today = '2026-12-31';

  it('filters each view', () => {
    expect(ids(selectTasks(tasks, 'today', { today }))).toEqual([1, 2]);
    expect(ids(selectTasks(tasks, 'upcoming', { today }))).toEqual([3]);
    expect(ids(selectTasks(tasks, 'inbox'))).toEqual([1, 3]);
    expect(ids(selectTasks(tasks, 'project', { projectId: 7 }))).toEqual([2]);
    expect(ids(selectTasks(tasks, 'completed'))).toEqual([4]);
    expect(ids(selectTasks(tasks, 'search', { query: 'milk' }))).toEqual([4]);
    expect(selectTasks(tasks, 'search', { query: ' ' })).toEqual([]);
  });
});
