import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { afterEach, expect, it, vi } from 'vitest';
import { App } from './App';
import { AuthProvider } from './auth/AuthContext';
import { ToastProvider } from './components/Toast';
import { I18nProvider } from './i18n';

const json = (status: number, body: unknown) => new Response(JSON.stringify(body), { status });

function renderAt(path: string) {
  localStorage.setItem('language-preference', 'en');
  render(
    <QueryClientProvider client={new QueryClient()}>
      <I18nProvider>
        <ToastProvider>
          <AuthProvider>
            <MemoryRouter initialEntries={[path]}>
              <App />
            </MemoryRouter>
          </AuthProvider>
        </ToastProvider>
      </I18nProvider>
    </QueryClientProvider>,
  );
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it('sends guests to the login page and shows a translated error for bad credentials', async () => {
  vi.stubGlobal('fetch', vi.fn(async (url: string) =>
    url.endsWith('/auth/refresh') ? json(401, {}) : json(401, { code: 'BAD_CREDENTIALS' })));
  renderAt('/today');
  await userEvent.type(await screen.findByLabelText('Email'), 'a@example.test');
  await userEvent.type(screen.getByLabelText('Password'), 'wrong');
  await userEvent.click(screen.getByRole('button', { name: 'Sign in' }));
  expect((await screen.findByRole('alert')).textContent).toBe('Invalid email or password');
});

it('restores a session and lists tasks', async () => {
  const user = { id: 1, name: 'Ann', email: 'a@example.test', avatarUrl: null, hasPassword: true };
  const task = { id: 1, title: 'Write docs', description: null, projectId: null, priority: 1, dueDate: null, dueTime: null, repeatRule: 'NONE', completedAt: null, archivedAt: null };
  vi.stubGlobal('fetch', vi.fn(async (url: string) => {
    if (url.endsWith('/auth/refresh')) return json(200, { accessToken: 't', user });
    return json(200, url.includes('/tasks') ? [task] : []);
  }));
  renderAt('/inbox');
  expect(await screen.findByText('Write docs')).toBeDefined();
});
