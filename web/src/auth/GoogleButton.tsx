import { useEffect, useRef } from 'react';
import { useI18n } from '../i18n';

declare global {
  interface Window {
    __CONFIG__?: { googleClientId?: string };
    google?: {
      accounts: {
        id: {
          initialize: (config: { client_id: string; callback: (response: { credential: string }) => void }) => void;
          renderButton: (element: HTMLElement, options: Record<string, unknown>) => void;
        };
      };
    };
  }
}

const SCRIPT = 'https://accounts.google.com/gsi/client';

/** Renders nothing unless a Google client ID is configured. */
export function GoogleButton({ onCredential }: { onCredential: (idToken: string) => void }) {
  const clientId = window.__CONFIG__?.googleClientId;
  const ref = useRef<HTMLDivElement>(null);
  const callback = useRef(onCredential);
  const { language } = useI18n();

  useEffect(() => {
    callback.current = onCredential;
  }, [onCredential]);

  useEffect(() => {
    if (!clientId) return;
    const render = () => {
      if (!window.google || !ref.current) return;
      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: (response) => callback.current(response.credential),
      });
      window.google.accounts.id.renderButton(ref.current, { width: 320, size: 'large', locale: language });
    };
    if (window.google) return render();
    let script = document.querySelector<HTMLScriptElement>(`script[src="${SCRIPT}"]`);
    if (!script) {
      script = document.head.appendChild(Object.assign(document.createElement('script'), { src: SCRIPT, async: true }));
    }
    script.addEventListener('load', render);
    return () => script.removeEventListener('load', render);
  }, [clientId, language]);

  return clientId ? <div ref={ref} className="google-button" /> : null;
}
