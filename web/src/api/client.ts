import type { Session } from './types';

const BASE = '/api/v1';

export class ApiError extends Error {
  readonly status: number;
  readonly code: string;
  readonly fields: Record<string, string>;

  constructor(status: number, code: string, message: string, fields: Record<string, string> = {}) {
    super(message);
    this.status = status;
    this.code = code;
    this.fields = fields;
  }
}

let accessToken: string | null = null;
let onSessionLost: () => void = () => {};
let refreshing: Promise<Session | null> | null = null;

export const setAccessToken = (token: string | null) => {
  accessToken = token;
};
export const setSessionLostHandler = (handler: () => void) => {
  onSessionLost = handler;
};

async function send(path: string, method: string, body: unknown): Promise<Response> {
  // The server writes emails in the language the page is showing, not just the browser's.
  const headers: Record<string, string> = { 'X-Client': 'web', 'Accept-Language': document.documentElement.lang || 'en' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (accessToken) headers.Authorization = `Bearer ${accessToken}`;
  try {
    return await fetch(BASE + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0, 'NETWORK', 'Network error');
  }
}

async function toError(response: Response): Promise<ApiError> {
  const problem = await response.json().catch(() => ({}));
  return new ApiError(response.status, problem.code ?? 'UNKNOWN', problem.detail ?? response.statusText, problem.errors);
}

/**
 * Exchanges the HttpOnly refresh cookie for a new access token. Single-flight within the tab and
 * serialised across tabs, because each refresh token works only once.
 */
export function refreshSession(): Promise<Session | null> {
  refreshing ??= (async () => {
    const run = async () => {
      const response = await send('/auth/refresh', 'POST', undefined);
      if (response.status === 401) return null;
      if (!response.ok) throw await toError(response);
      const session = (await response.json()) as Session;
      accessToken = session.accessToken;
      return session;
    };
    return navigator.locks ? await navigator.locks.request('todolist-refresh', run) : await run();
  })().finally(() => {
    refreshing = null;
  });
  return refreshing;
}

export async function api<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  let response = await send(path, method, body);
  if (response.status === 401 && !path.startsWith('/auth/')) {
    if (await refreshSession()) {
      response = await send(path, method, body);
    } else {
      onSessionLost();
    }
  }
  if (!response.ok) throw await toError(response);
  const text = await response.text();
  return (text ? JSON.parse(text) : undefined) as T;
}
