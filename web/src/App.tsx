import { Navigate, Outlet, Route, Routes } from 'react-router';
import { useAuth } from './auth/AuthContext';
import { ForgotPasswordPage, LoginPage, RegisterPage } from './auth/AuthPages';
import { ConfirmProvider } from './components/ui/Confirm';
import { AppLayout } from './features/layout/AppLayout';
import { HelpPage } from './features/pages/HelpPage';
import { OverviewPage } from './features/pages/OverviewPage';
import { SettingsPage } from './features/pages/SettingsPage';
import { TasksPage } from './features/pages/TasksPage';
import type { ViewId } from './features/tasks/views';
import { useI18n } from './i18n';
import { useGlassLight } from './lib/glass';

/** Route guard for both sides: signed-in users skip the login pages and guests cannot enter the app. */
function Guard({ signedIn }: { signedIn: boolean }) {
  const { user } = useAuth();
  const { t } = useI18n();
  if (user === undefined) return <p className="splash">{t('common.loading')}</p>;
  if (Boolean(user) === signedIn) return <Outlet />;
  return <Navigate to={signedIn ? '/login' : '/today'} replace />;
}

const VIEWS: ViewId[] = ['inbox', 'today', 'upcoming', 'search', 'completed', 'archive'];

export function App() {
  useGlassLight();
  return (
    <ConfirmProvider>
      <Routes>
        <Route element={<Guard signedIn={false} />}>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        </Route>
        <Route element={<Guard signedIn />}>
          <Route element={<AppLayout />}>
            {VIEWS.map((view) => <Route key={view} path={view} element={<TasksPage key={view} view={view} />} />)}
            <Route path="projects/:projectId" element={<TasksPage view="project" />} />
            <Route path="overview" element={<OverviewPage />} />
            <Route path="settings" element={<SettingsPage />} />
            <Route path="help" element={<HelpPage />} />
          </Route>
        </Route>
        <Route path="*" element={<Navigate to="/today" replace />} />
      </Routes>
    </ConfirmProvider>
  );
}
