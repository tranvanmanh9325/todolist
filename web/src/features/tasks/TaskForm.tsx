import { useState, type FormEvent } from 'react';
import { useProjects } from '../../api/hooks';
import type { RepeatRule, Task, TaskInput } from '../../api/types';
import { useI18n } from '../../i18n';
import { addDays } from '../../lib/dates';

const REPEATS: RepeatRule[] = ['NONE', 'DAILY', 'WEEKDAYS', 'WEEKLY', 'MONTHLY', 'YEARLY'];
const DURATIONS = [15, 30, 45, 60, 90, 120, 180, 240];
const REMINDERS = [0, 10, 30, 60, 120, 1440];

const emptyTask: TaskInput = {
  title: '', description: null, projectId: null, priority: 4, dueDate: null, dueTime: null,
  durationMinutes: null, repeatRule: 'NONE', reminderMinutes: null,
};

function toInput(task: Task): TaskInput {
  const { title, description, projectId, priority, dueDate, dueTime, durationMinutes, repeatRule, reminderMinutes } = task;
  return { title, description, projectId, priority, dueDate, dueTime: dueTime?.slice(0, 5) ?? null, durationMinutes, repeatRule, reminderMinutes };
}

function quickDates() {
  const day = new Date().getDay();
  return [
    ['due.today', addDays(0)],
    ['due.tomorrow', addDays(1)],
    ['due.weekend', addDays(day === 6 ? 7 : 6 - day)],
    ['due.nextWeek', addDays(((8 - day) % 7) || 7)],
  ] as const;
}

interface Props {
  task?: Task;
  defaults?: Partial<TaskInput>;
  busy?: boolean;
  onSubmit: (input: TaskInput) => void;
  onCancel: () => void;
}

export function TaskForm({ task, defaults, busy, onSubmit, onCancel }: Props) {
  const { t } = useI18n();
  const projects = useProjects();
  const [input, setInput] = useState<TaskInput>(() => (task ? toInput(task) : { ...emptyTask, ...defaults }));
  const set = (patch: Partial<TaskInput>) => setInput((current) => ({ ...current, ...patch }));
  const numberOrNull = (value: string) => (value === '' ? null : Number(value));

  function submit(event: FormEvent) {
    event.preventDefault();
    if (input.title.trim()) onSubmit(input);
  }

  return (
    <form className="task-form card" onSubmit={submit}>
      <input className="title-input" autoFocus required maxLength={500} placeholder={t('task.title')} aria-label={t('task.title')}
        value={input.title} onChange={(e) => set({ title: e.target.value })} />
      <textarea rows={2} maxLength={5000} placeholder={t('task.description')} aria-label={t('task.description')}
        value={input.description ?? ''} onChange={(e) => set({ description: e.target.value || null })} />

      <div className="chips">
        {quickDates().map(([key, date]) => (
          <button key={key} type="button" className="chip" aria-pressed={input.dueDate === date} onClick={() => set({ dueDate: date })}>
            {t(key)}
          </button>
        ))}
      </div>

      <div className="form-grid">
        <label>{t('task.date')}
          <input type="date" value={input.dueDate ?? ''} onChange={(e) => set(e.target.value
            ? { dueDate: e.target.value }
            : { dueDate: null, dueTime: null, repeatRule: 'NONE', reminderMinutes: null })} />
        </label>
        <label>{t('task.time')}
          <input type="time" disabled={!input.dueDate} value={input.dueTime ?? ''}
            onChange={(e) => set({ dueTime: e.target.value || null, ...(e.target.value ? {} : { reminderMinutes: null }) })} />
        </label>
        <label>{t('task.duration')}
          <select value={input.durationMinutes ?? ''} onChange={(e) => set({ durationMinutes: numberOrNull(e.target.value) })}>
            <option value="">{t('task.none')}</option>
            {DURATIONS.map((n) => <option key={n} value={n}>{t('task.minutes', { n })}</option>)}
          </select>
        </label>
        <label>{t('task.repeat')}
          <select disabled={!input.dueDate} value={input.repeatRule} onChange={(e) => set({ repeatRule: e.target.value as RepeatRule })}>
            {REPEATS.map((rule) => <option key={rule} value={rule}>{t(`repeat.${rule}`)}</option>)}
          </select>
        </label>
        <label>{t('task.reminder')}
          <select disabled={!input.dueTime} value={input.reminderMinutes ?? ''} onChange={(e) => set({ reminderMinutes: numberOrNull(e.target.value) })}>
            <option value="">{t('task.none')}</option>
            {REMINDERS.map((n) => <option key={n} value={n}>{n === 0 ? t('task.atTime') : t('task.minutesBefore', { n })}</option>)}
          </select>
        </label>
        <label>{t('task.priority')}
          <select value={input.priority} onChange={(e) => set({ priority: Number(e.target.value) })}>
            {[1, 2, 3, 4].map((n) => <option key={n} value={n}>P{n}</option>)}
          </select>
        </label>
        <label>{t('task.project')}
          <select value={input.projectId ?? ''} onChange={(e) => set({ projectId: numberOrNull(e.target.value) })}>
            <option value="">{t('nav.inbox')}</option>
            {projects.data?.map((project) => <option key={project.id} value={project.id}>{project.name}</option>)}
          </select>
        </label>
      </div>

      <div className="form-actions">
        <button type="button" onClick={onCancel}>{t('common.cancel')}</button>
        <button className="primary" disabled={busy || !input.title.trim()}>{task ? t('common.save') : t('nav.addTask')}</button>
      </div>
    </form>
  );
}
