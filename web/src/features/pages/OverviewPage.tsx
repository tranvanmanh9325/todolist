import { useProjects, useTasks } from '../../api/hooks';
import { useI18n } from '../../i18n';
import { isoDate } from '../../lib/dates';

export function OverviewPage() {
  const { t } = useI18n();
  const tasks = useTasks();
  const projects = useProjects();
  const all = tasks.data ?? [];
  const today = isoDate();

  const stats = [
    ['overview.total', all.length],
    ['overview.open', all.filter((task) => !task.completedAt).length],
    ['nav.completed', all.filter((task) => task.completedAt).length],
    ['overview.overdue', all.filter((task) => !task.completedAt && task.dueDate && task.dueDate < today).length],
  ] as const;

  const groups = [{ id: null, name: t('nav.inbox'), color: '#9ca3af' }, ...(projects.data ?? [])]
    .map((group) => ({ ...group, count: all.filter((task) => task.projectId === group.id).length }))
    .filter((group) => group.count > 0);

  return (
    <section className="page">
      <header><h1>{t('nav.overview')}</h1></header>
      <dl className="stats">
        {stats.map(([key, value]) => (
          <div key={key}><dt>{t(key)}</dt><dd>{value}</dd></div>
        ))}
      </dl>
      <h2>{t('overview.byProject')}</h2>
      {groups.length === 0 && <p className="muted">{t('empty.none')}</p>}
      <ul className="bars card">
        {groups.map((group) => (
          <li key={group.id ?? 'inbox'}>
            <span>{group.name}</span>
            <div><i style={{ width: `${(group.count / all.length) * 100}%`, background: group.color }} /></div>
            <span>{group.count} ({Math.round((group.count / all.length) * 100)}%)</span>
          </li>
        ))}
      </ul>
    </section>
  );
}
