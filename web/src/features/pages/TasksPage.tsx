import { Plus, Search, X } from 'lucide-react';
import { useState } from 'react';
import { Button, Input, SearchField } from 'react-aria-components';
import { useParams } from 'react-router';
import { useProjects, useTaskActions, useTasks } from '../../api/hooks';
import type { TaskInput } from '../../api/types';
import { errorKey, useI18n } from '../../i18n';
import { isoDate } from '../../lib/dates';
import { TaskForm } from '../tasks/TaskForm';
import { TaskItem } from '../tasks/TaskItem';
import { selectTasks, type ViewId } from '../tasks/views';

export function TasksPage({ view }: { view: ViewId }) {
  const { t } = useI18n();
  const projectId = Number(useParams().projectId) || undefined;
  const tasks = useTasks(view === 'archive');
  const projects = useProjects();
  const { save } = useTaskActions();
  const [adding, setAdding] = useState(false);
  const [query, setQuery] = useState('');

  const title = view === 'project'
    ? (projects.data?.find((p) => p.id === projectId)?.name ?? '')
    : t(`nav.${view}`);
  const visible = selectTasks(tasks.data ?? [], view, { projectId, query });
  const canAdd = view === 'inbox' || view === 'today' || view === 'upcoming' || view === 'project';
  const defaults: Partial<TaskInput> = {
    projectId: view === 'project' ? (projectId ?? null) : null,
    dueDate: view === 'today' ? isoDate() : null,
  };

  return (
    <section className="page">
      <header>
        <h1>{title}</h1>
        {visible.length > 0 && <span className="muted">{t('task.count', { n: visible.length })}</span>}
      </header>

      {view === 'search' && (
        <SearchField className="search" aria-label={t('nav.search')} value={query} onChange={setQuery} autoFocus>
          <Search size={17} aria-hidden="true" />
          <Input placeholder={t('nav.search')} />
          <Button className="icon search-clear" aria-label={t('common.clear')}><X size={15} /></Button>
        </SearchField>
      )}

      {tasks.isPending && <p className="muted">{t('common.loading')}</p>}
      {tasks.isError && (
        <p className="error" role="alert">
          {t(errorKey(tasks.error))} <button type="button" onClick={() => void tasks.refetch()}>{t('common.retry')}</button>
        </p>
      )}

      <ul className="task-list">
        {visible.map((task) => <TaskItem key={task.id} task={task} />)}
      </ul>

      {tasks.isSuccess && visible.length === 0 && !adding && (
        <div className="empty">
          <img src="/assets/sparkle.png" alt="" />
          <h2>{t(view === 'search' && !query ? 'empty.search' : canAdd ? 'empty.title' : 'empty.none')}</h2>
          {canAdd && <p className="muted">{t('empty.hint')}</p>}
        </div>
      )}

      {canAdd && (adding
        ? <TaskForm key={`${view}-${projectId}`} defaults={defaults} busy={save.isPending} onCancel={() => setAdding(false)}
            onSubmit={(input) => save.mutate({ input }, { onSuccess: () => setAdding(false) })} />
        : <button type="button" className="add-task" onClick={() => setAdding(true)}><Plus size={18} /> {t('nav.addTask')}</button>)}
    </section>
  );
}
