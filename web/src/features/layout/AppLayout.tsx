import { Archive, CalendarDays, CalendarRange, ChartPie, CircleCheck, CircleHelp, Inbox, LogOut, Menu, PanelLeft, Plus, Search, Settings, Trash2 } from 'lucide-react';
import { useRef, useState, type FormEvent } from 'react';
import { Focusable } from 'react-aria-components';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router';
import { useProjectActions, useProjects, useTaskActions, useTasks } from '../../api/hooks';
import { useAuth } from '../../auth/AuthContext';
import { Modal } from '../../components/Modal';
import { ColorPicker, PROJECT_COLORS } from '../../components/ui/ColorPicker';
import { useConfirm } from '../../components/ui/Confirm';
import { Hint } from '../../components/ui/Hint';
import { useI18n } from '../../i18n';
import { useRefraction } from '../../lib/glass';
import { FocusProvider } from '../focus/FocusProvider';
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
  const [name, setName] = useState('');
  const [color, setColor] = useState<string>(PROJECT_COLORS[0]);
  const confirm = useConfirm();

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!name.trim()) return;
    create.mutate({ name, color }, { onSuccess: () => { setAdding(false); setName(''); } });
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
          <input name="name" autoFocus maxLength={100} placeholder={t('project.name')} aria-label={t('project.name')}
            value={name} onChange={(e) => setName(e.target.value)} />
          <button className="primary" disabled={create.isPending || !name.trim()}>{t('common.save')}</button>
          <ColorPicker label={t('project.color')} value={color} onChange={setColor} />
        </form>
      )}
      {projects.data?.map((project) => (
        <div key={project.id} className="project-row">
          <NavLink to={`/projects/${project.id}`} className="nav-item">
            <i className="dot" style={{ background: project.color }} />
            <span>{project.name}</span>
          </NavLink>
          <button type="button" className="icon" aria-label={`${t('project.delete')}: ${project.name}`}
            onClick={async () => {
              if (!await confirm({ message: t('project.deleteConfirm'), action: t('project.delete') })) return;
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
    <FocusProvider>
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
              <Hint key={to} label={t(`nav.${key}`)} placement="right" isDisabled={!collapsed}>
                <Focusable>
                  <NavLink to={to} className="nav-item" aria-label={collapsed ? t(`nav.${key}`) : undefined}>
                    <Icon size={18} /> <span>{t(`nav.${key}`)}</span>
                    {(key === 'inbox' || key === 'today') && counts[key] > 0 && <span className="count">{counts[key]}</span>}
                  </NavLink>
                </Focusable>
              </Hint>
            ))}
          </nav>
          <Projects />
          <div className="sidebar-footer">
            <Hint label={t('nav.settings')} placement="right" isDisabled={!collapsed}>
              <Focusable>
                <NavLink to="/settings" className="nav-item" aria-label={collapsed ? t('nav.settings') : undefined}>
                  <Settings size={18} /> <span>{t('nav.settings')}</span>
                </NavLink>
              </Focusable>
            </Hint>
            <Hint label={t('nav.help')} placement="right" isDisabled={!collapsed}>
              <Focusable>
                <NavLink to="/help" className="nav-item" aria-label={collapsed ? t('nav.help') : undefined}>
                  <CircleHelp size={18} /> <span>{t('nav.help')}</span>
                </NavLink>
              </Focusable>
            </Hint>
            <Hint label={t('nav.logout')} placement="right" isDisabled={!collapsed}>
              <Focusable>
                <button type="button" className="nav-item" onClick={() => void signOut()} aria-label={collapsed ? t('nav.logout') : undefined}>
                  <LogOut size={18} /> <span>{t('nav.logout')}</span>
                </button>
              </Focusable>
            </Hint>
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
    </FocusProvider>
  );
}
