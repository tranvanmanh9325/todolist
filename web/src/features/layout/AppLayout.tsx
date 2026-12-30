import { Archive, CalendarDays, CalendarRange, ChartPie, CircleCheck, CircleHelp, Inbox, LogOut, Menu, PanelLeft, Plus, Search, Settings, Trash2 } from 'lucide-react';
import { useRef, useState, type FormEvent } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router';
import { useProjectActions, useProjects, useTaskActions, useTasks } from '../../api/hooks';
import { useAuth } from '../../auth/AuthContext';
import { Modal } from '../../components/Modal';
import { useI18n } from '../../i18n';
import { useRefraction } from '../../lib/glass';
import { TaskForm } from '../tasks/TaskForm';
import { selectTasks } from '../tasks/views';
import { useReminders } from './useReminders';

const NAV = [
  ['/search', 'search', Search],
  ['/inbox', 'inbox', Inbox],
  ['/today', 'today', CalendarDays],
  ['/upcoming', 'upcoming', CalendarRange],
  ['/overview', 'overview', ChartPie],
  ['/completed', 'completed', CircleCheck],
  ['/archive', 'archive', Archive],
] as const;

/** The views people switch between most, kept within thumb reach on phones. */
const TABS = [
  ['/today', 'today', CalendarDays],
  ['/inbox', 'inbox', Inbox],
  ['/upcoming', 'upcoming', CalendarRange],
  ['/search', 'search', Search],
] as const;

function Projects() {
  const { t } = useI18n();
  const projects = useProjects();
  const { create, remove } = useProjectActions();
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const [adding, setAdding] = useState(false);

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    create.mutate({ name: String(data.get('name')), color: String(data.get('color')) }, { onSuccess: () => setAdding(false) });
  }

  return (
    <div className="projects">
      <div className="projects-header">
        <h2>{t('nav.projects')}</h2>
        <button type="button" className="icon" aria-label={t('project.new')} aria-expanded={adding} onClick={() => setAdding(!adding)}>
          <Plus size={16} />
        </button>
      </div>
      {adding && (
        <form onSubmit={submit} className="inline-form">
          <input type="color" name="color" defaultValue="#db4c3f" aria-label={t('project.color')} />
          <input name="name" required autoFocus maxLength={100} placeholder={t('project.name')} aria-label={t('project.name')} />
          <button className="primary" disabled={create.isPending}>{t('common.save')}</button>
        </form>
      )}
      {projects.data?.map((project) => (
        <div key={project.id} className="project-row">
          <NavLink to={`/projects/${project.id}`} className="nav-item">
            <i className="dot" style={{ background: project.color }} />
            <span>{project.name}</span>
          </NavLink>
          <button type="button" className="icon" aria-label={`${t('project.delete')}: ${project.name}`}
            onClick={() => {
              if (!window.confirm(t('project.deleteConfirm'))) return;
              remove.mutate(project.id);
              if (pathname === `/projects/${project.id}`) navigate('/inbox');
            }}>
            <Trash2 size={14} />
          </button>
        </div>
      ))}
    </div>
  );
}

export function AppLayout() {
  const { t } = useI18n();
  const { user, signOut } = useAuth();
  const tasks = useTasks();
  const { save } = useTaskActions();
  const { pathname } = useLocation();
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpenAt, setMobileOpenAt] = useState<string | null>(null);
  const [quickAdd, setQuickAdd] = useState(false);
  useReminders();
  const sidebar = useRef<HTMLElement>(null);
  const tabbar = useRef<HTMLElement>(null);
  useRefraction(sidebar);
  useRefraction(tabbar);

  // Navigating changes the path, which closes the drawer on small screens.
  const mobileOpen = mobileOpenAt === pathname;
  const counts = {
    inbox: selectTasks(tasks.data ?? [], 'inbox').length,
    today: selectTasks(tasks.data ?? [], 'today').length,
  };

  return (
    <div className={`app${collapsed ? ' collapsed' : ''}${mobileOpen ? ' drawer-open' : ''}`}>
      {mobileOpen && <div className="backdrop" onClick={() => setMobileOpenAt(null)} />}
      <aside className="sidebar glass spot" ref={sidebar}>
        <div className="sidebar-scroll">
        <div className="sidebar-header">
          {user?.avatarUrl
            ? <img className="avatar" src={user.avatarUrl} alt="" referrerPolicy="no-referrer" />
            : <span className="avatar">{user?.name.charAt(0).toUpperCase()}</span>}
          <span className="username">{user?.name}</span>
          <button type="button" className="icon collapse" aria-label={t('nav.menu')} aria-expanded={!collapsed} onClick={() => setCollapsed(!collapsed)}>
            <PanelLeft size={18} />
          </button>
        </div>
        <button type="button" className="nav-item add-task primary" onClick={() => setQuickAdd(true)}>
          <Plus size={18} /> <span>{t('nav.addTask')}</span>
        </button>
        <nav>
          {NAV.map(([to, key, Icon]) => (
            <NavLink key={to} to={to} className="nav-item" title={t(`nav.${key}`)}>
              <Icon size={18} /> <span>{t(`nav.${key}`)}</span>
              {(key === 'inbox' || key === 'today') && counts[key] > 0 && <span className="count">{counts[key]}</span>}
            </NavLink>
          ))}
        </nav>
        <Projects />
        <div className="sidebar-footer">
          <NavLink to="/settings" className="nav-item" title={t('nav.settings')}><Settings size={18} /> <span>{t('nav.settings')}</span></NavLink>
          <NavLink to="/help" className="nav-item" title={t('nav.help')}><CircleHelp size={18} /> <span>{t('nav.help')}</span></NavLink>
          <button type="button" className="nav-item" title={t('nav.logout')} onClick={() => void signOut()}><LogOut size={18} /> <span>{t('nav.logout')}</span></button>
        </div>
        </div>
      </aside>
      <main className="content">
        <Outlet />
      </main>
      <nav className="tabbar glass spot" ref={tabbar} aria-label={t('nav.menu')}>
        {TABS.map(([to, key, Icon]) => (
          <NavLink key={to} to={to}>
            <Icon size={20} aria-hidden="true" /> <span>{t(`nav.${key}`)}</span>
          </NavLink>
        ))}
        <button type="button" className="icon menu-button" onClick={() => setMobileOpenAt(pathname)}>
          <Menu size={20} aria-hidden="true" /> <span>{t('nav.menu')}</span>
        </button>
      </nav>
      {quickAdd && (
        <Modal label={t('nav.addTask')} onClose={() => setQuickAdd(false)}>
          <TaskForm busy={save.isPending} onCancel={() => setQuickAdd(false)}
            onSubmit={(input) => save.mutate({ input }, { onSuccess: () => setQuickAdd(false) })} />
        </Modal>
      )}
    </div>
  );
}
