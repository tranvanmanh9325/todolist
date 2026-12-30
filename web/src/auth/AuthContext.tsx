import { useQueryClient } from '@tanstack/react-query';
import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { api, refreshSession, setAccessToken, setSessionLostHandler } from '../api/client';
import type { Session, User } from '../api/types';

interface Auth {
  /** undefined while the stored session is being restored. */
  user: User | null | undefined;
  signIn: (path: 'login' | 'register' | 'google', body: object) => Promise<void>;
  signOut: () => Promise<void>;
  clear: () => void;
  setUser: (user: User) => void;
}

const Context = createContext<Auth | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null | undefined>(undefined);
  const queries = useQueryClient();

  const clear = useCallback(() => {
    setAccessToken(null);
    queries.clear();
    setUser(null);
  }, [queries]);

  useEffect(() => {
    setSessionLostHandler(clear);
    refreshSession()
      .then((session) => setUser(session?.user ?? null))
      .catch(() => setUser(null));
  }, [clear]);

  const signIn = useCallback<Auth['signIn']>(async (path, body) => {
    const session = await api<Session>(`/auth/${path}`, 'POST', body);
    setAccessToken(session.accessToken);
    setUser(session.user);
  }, []);

  const signOut = useCallback(async () => {
    await api('/auth/logout', 'POST').catch(() => {});
    clear();
  }, [clear]);

  const value = useMemo(() => ({ user, signIn, signOut, clear, setUser }), [user, signIn, signOut, clear]);
  return <Context value={value}>{children}</Context>;
}

export function useAuth(): Auth {
  const context = useContext(Context);
  if (!context) throw new Error('AuthProvider is missing');
  return context;
}
