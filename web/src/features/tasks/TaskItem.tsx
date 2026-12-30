import { Archive, ArchiveRestore, CalendarDays, Copy, Flag, MessageSquare, Pencil, Repeat, Timer, Trash2 } from 'lucide-react';
import { useState } from 'react';
import { Button } from 'react-aria-components';
import { useProjects, useTaskActions } from '../../api/hooks';
import type { Task } from '../../api/types';
import { Modal } from '../../components/Modal';
import { useConfirm } from '../../components/ui/Confirm';
import { Hint } from '../../components/ui/Hint';
import { useI18n } from '../../i18n';
import { dueTone, parseDate } from '../../lib/dates';
import { countdown } from '../../lib/focus';
import { useFocus, useNow } from '../focus/context';
import { Comments } from './Comments';
import { TaskForm } from './TaskForm';

export function TaskItem({ task }: { task: Task }) {
  const { t, language } = useI18n();
  const { save, action, remove } = useTaskActions();
  const projects = useProjects();
  const confirm = useConfirm();
  const [editing, setEditing] = useState(false);
  const [commenting, setCommenting] = useState(false);
  const done = task.completedAt !== null;
  const focus = useFocus();
  const now = useNow(30_000, !done && task.dueDate !== null);
  const left = !done && task.dueDate ? countdown(task.dueDate, task.dueTime, language, new Date(now)) : null;
  const project = projects.data?.find((p) => p.id === task.projectId);
  const due = task.dueDate
    ? parseDate(task.dueDate).toLocaleDateString(language, { weekday: 'short', day: 'numeric', month: 'short' })
    : null;

  if (editing) {
    return (
      <li>
        <TaskForm task={task} busy={save.isPending} onCancel={() => setEditing(false)}
          onSubmit={(input) => save.mutate({ id: task.id, input }, { onSuccess: () => setEditing(false) })} />
      </li>
    );
  }

  const iconButton = (label: string, Icon: typeof Pencil, onClick: () => void) => (
    <Hint label={label}>
      <Button className="icon" aria-label={label} onPress={onClick}>
        <Icon size={16} />
      </Button>
    </Hint>
  );

  return (
    <li className={`task-item${done ? ' done' : ''}`}>
      <button type="button" className={`check p${task.priority}`} role="checkbox" aria-checked={done}
        aria-label={t(done ? 'task.reopen' : 'task.complete')} disabled={action.isPending}
        onClick={() => action.mutate({ id: task.id, verb: done ? 'reopen' : 'complete' })}>
        ✓
      </button>
      <div className="task-text">
        <span className="task-title">{task.title}</span>
        {task.description && <span className="muted small">{task.description}</span>}
        <span className="task-meta small">
          {due && task.dueDate && (
            <span className={`due ${done ? '' : dueTone(task.dueDate)}`}>
              <CalendarDays size={13} /> {due}{task.dueTime && ` ${task.dueTime.slice(0, 5)}`}
            </span>
          )}
          {left && task.dueDate && <span className={`countdown ${dueTone(task.dueDate)}`}>{left}</span>}
          {task.repeatRule !== 'NONE' && <span><Repeat size={13} /> {t(`repeat.${task.repeatRule}`)}</span>}
          {task.priority < 4 && <span className={`p${task.priority}`}><Flag size={13} /> P{task.priority}</span>}
          <span className="project-tag">
            {project && <i className="dot" style={{ background: project.color }} />}
            {project?.name ?? t('nav.inbox')}
          </span>
        </span>
      </div>
      <div className="task-actions">
        {!task.archivedAt && !done && iconButton(t('focus.start'), Timer, () => focus.start(task))}
        {!task.archivedAt && iconButton(t('task.edit'), Pencil, () => setEditing(true))}
        {iconButton(t('task.comments'), MessageSquare, () => setCommenting(true))}
        {!task.archivedAt && iconButton(t('task.duplicate'), Copy, () => action.mutate({ id: task.id, verb: 'duplicate' }))}
        {task.archivedAt
          ? iconButton(t('task.unarchive'), ArchiveRestore, () => action.mutate({ id: task.id, verb: 'unarchive' }))
          : iconButton(t('task.archive'), Archive, () => action.mutate({ id: task.id, verb: 'archive' }))}
        {iconButton(t('task.delete'), Trash2, () => void confirm({ message: t('task.deleteConfirm'), action: t('task.delete') })
          .then((ok) => { if (ok) remove.mutate(task.id); }))}
      </div>
      {commenting && (
        <Modal label={t('task.comments')} onClose={() => setCommenting(false)}>
          <h2>{task.title}</h2>
          <Comments taskId={task.id} />
          <div className="form-actions"><button type="button" onClick={() => setCommenting(false)}>{t('common.cancel')}</button></div>
        </Modal>
      )}
    </li>
  );
}
