import { Flag, Inbox } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { useProjects } from '../../api/hooks';
import type { RepeatRule, Task, TaskInput } from '../../api/types';
import { DateField, TimeField } from '../../components/ui/DateTime';
import { Select } from '../../components/ui/Select';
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
  const numberOrNull = (value: string) => (value === 'none' ? null : Number(value));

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
        <DateField label={t('task.date')} value={input.dueDate} onChange={(dueDate) => set(dueDate
          ? { dueDate }
          : { dueDate: null, dueTime: null, repeatRule: 'NONE', reminderMinutes: null })} />
        <TimeField label={t('task.time')} isDisabled={!input.dueDate} value={input.dueTime}
          onChange={(dueTime) => set({ dueTime, ...(dueTime ? {} : { reminderMinutes: null }) })} />
        <Select label={t('task.duration')} value={String(input.durationMinutes ?? 'none')}
          onChange={(value) => set({ durationMinutes: numberOrNull(value) })}
          options={[{ id: 'none', label: t('task.none') }, ...DURATIONS.map((n) => ({ id: String(n), label: t('task.minutes', { n }) }))]} />
        <Select<RepeatRule> label={t('task.repeat')} isDisabled={!input.dueDate} value={input.repeatRule}
          onChange={(repeatRule) => set({ repeatRule })}
          options={REPEATS.map((rule) => ({ id: rule, label: t(`repeat.${rule}`) }))} />
        <Select label={t('task.reminder')} isDisabled={!input.dueTime} value={String(input.reminderMinutes ?? 'none')}
          onChange={(value) => set({ reminderMinutes: numberOrNull(value) })}
          options={[{ id: 'none', label: t('task.none') }, ...REMINDERS.map((n) => ({
            id: String(n), label: n === 0 ? t('task.atTime') : t('task.minutesBefore', { n }),
          }))]} />
        <Select label={t('task.priority')} value={String(input.priority)} onChange={(value) => set({ priority: Number(value) })}
          options={[1, 2, 3, 4].map((n) => ({ id: String(n), label: `P${n}`, icon: <Flag size={14} className={`p${n}`} aria-hidden="true" /> }))} />
        <Select label={t('task.project')} value={String(input.projectId ?? 'none')}
          onChange={(value) => set({ projectId: numberOrNull(value) })}
          options={[
            { id: 'none', label: t('nav.inbox'), icon: <Inbox size={14} aria-hidden="true" /> },
            ...(projects.data ?? []).map((project) => ({
              id: String(project.id), label: project.name, icon: <i className="dot" style={{ background: project.color }} />,
            })),
          ]} />
      </div>

      <div className="form-actions">
        <button type="button" onClick={onCancel}>{t('common.cancel')}</button>
        <button className="primary" disabled={busy || !input.title.trim()}>{task ? t('common.save') : t('nav.addTask')}</button>
      </div>
    </form>
  );
}
