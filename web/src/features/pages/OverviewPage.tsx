import { useFocusDays, useProjects, useTasks } from '../../api/hooks';
import { useI18n } from '../../i18n';
import { addDays, isoDate, parseDate } from '../../lib/dates';
import { useFocus } from '../focus/context';
import { DEFAULT_FOCUS_MINUTES } from '../../lib/focus';

export function OverviewPage() {
  const { t, language } = useI18n();
  const focus = useFocus();
  const days = useFocusDays(addDays(-6));
  const week = [-6, -5, -4, -3, -2, -1, 0].map((offset) => {
    const day = addDays(offset);
    return { day, minutes: days.data?.find((d) => d.day === day)?.minutes ?? 0 };
  });
  const best = Math.max(...week.map((d) => d.minutes), 1);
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
      <div className="focus-head">
        <h2>{t('focus.stats')}</h2>
        <button type="button" className="primary" onClick={() => focus.start()}>
          {t('focus.startFor', { n: DEFAULT_FOCUS_MINUTES })}
        </button>
      </div>
      <p className="muted">{t('focus.summary', { today: week[6]?.minutes ?? 0, week: week.reduce((sum, d) => sum + d.minutes, 0) })}</p>
      <ul className="focus-week card">
        {week.map(({ day, minutes }) => (
          <li key={day} aria-label={`${parseDate(day).toLocaleDateString(language, { weekday: 'long' })}: ${t('task.minutes', { n: minutes })}`}>
            <span aria-hidden="true">{minutes || ''}</span>
            <i style={{ height: `${(minutes / best) * 100}%` }} />
            <span aria-hidden="true">{parseDate(day).toLocaleDateString(language, { weekday: 'short' })}</span>
          </li>
        ))}
      </ul>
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
