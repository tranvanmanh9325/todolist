import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useToast } from '../components/Toast';
import { errorKey, useI18n } from '../i18n';
import { api } from './client';
import type { Comment, DailyFocus, Project, Task, TaskInput } from './types';

export const useTasks = (archived = false) =>
  useQuery({
    queryKey: ['tasks', { archived }],
    queryFn: () => api<Task[]>(`/tasks?archived=${archived}`),
  });

export const useProjects = () =>
  useQuery({ queryKey: ['projects'], queryFn: () => api<Project[]>('/projects') });

export const useFocusDays = (from: string) =>
  useQuery({ queryKey: ['focus', from], queryFn: () => api<DailyFocus[]>(`/focus-sessions?from=${from}`) });

export const useComments = (taskId: number) =>
  useQuery({ queryKey: ['comments', taskId], queryFn: () => api<Comment[]>(`/tasks/${taskId}/comments`) });

/** Shared mutation behaviour: refresh the affected lists and surface errors as a toast. */
function useWrite<V, R = unknown>(run: (vars: V) => Promise<R>, ...keys: string[]) {
  const client = useQueryClient();
  const toast = useToast();
  const { t } = useI18n();
  return useMutation({
    mutationFn: run,
    onError: (error) => toast(t(errorKey(error)), 'error'),
    onSettled: () => Promise.all(keys.map((key) => client.invalidateQueries({ queryKey: [key] }))),
  });
}

export function useTaskActions() {
  return {
    save: useWrite(({ id, input }: { id?: number; input: TaskInput }) =>
      id ? api<Task>(`/tasks/${id}`, 'PUT', input) : api<Task>('/tasks', 'POST', input), 'tasks'),
    action: useWrite(({ id, verb }: { id: number; verb: 'complete' | 'reopen' | 'archive' | 'unarchive' | 'duplicate' }) =>
      api<Task>(`/tasks/${id}/${verb}`, 'POST'), 'tasks'),
    remove: useWrite((id: number) => api<void>(`/tasks/${id}`, 'DELETE'), 'tasks'),
  };
}

export function useProjectActions() {
  return {
    create: useWrite((input: Omit<Project, 'id'>) => api<Project>('/projects', 'POST', input), 'projects'),
    remove: useWrite((id: number) => api<void>(`/projects/${id}`, 'DELETE'), 'projects', 'tasks'),
  };
}

export function useFocusActions() {
  return {
    record: useWrite((session: { taskId: number | null; minutes: number; day: string }) =>
      api<void>('/focus-sessions', 'POST', session), 'focus'),
  };
}

export function useCommentActions(taskId: number) {
  return {
    add: useWrite((body: string) => api<Comment>(`/tasks/${taskId}/comments`, 'POST', { body }), 'comments'),
    remove: useWrite((id: number) => api<void>(`/tasks/${taskId}/comments/${id}`, 'DELETE'), 'comments'),
  };
}
