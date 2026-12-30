import { Pause, Play, Square } from 'lucide-react';
import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react';
import { useFocusActions } from '../../api/hooks';
import { useAuth } from '../../auth/AuthContext';
import { Select } from '../../components/ui/Select';
import { useI18n } from '../../i18n';
import { isoDate } from '../../lib/dates';
import {
  BREAK_MINUTES, clock, DEFAULT_FOCUS_MINUTES, pause, resume, spentMinutes, startTimer, timeLeft, type Timer,
} from '../../lib/focus';
import { chime, playSound, SOUNDS, stopSound, type Sound } from '../../lib/sound';
import { FocusContext, useNow, type Focus } from './context';

const TIMER_KEY = 'focus-timer';
const SOUND_KEY = 'focus-sound';

/** Read from storage on every change, so two open tabs share one timer and record it once. */
function stored(userId: number): Timer | null {
  try {
    const timer = JSON.parse(localStorage.getItem(TIMER_KEY) ?? 'null') as Timer | null;
    return timer?.userId === userId ? timer : null;
  } catch {
    return null;
  }
}

export function FocusProvider({ children }: { children: ReactNode }) {
  const { t } = useI18n();
  const userId = useAuth().user?.id ?? 0;
  const { record } = useFocusActions();
  const [timer, setTimer] = useState(() => stored(userId));
  const [sound, setSound] = useState<Sound>(() => SOUNDS.find((s) => s === localStorage.getItem(SOUND_KEY)) ?? 'off');
  const [volume, setVolume] = useState(0.5);
  const running = timer?.endsAt != null;
  const now = useNow(250, running);
  // `now` can lag right after starting or resuming, so never show more than was left at that moment.
  const left = timer ? Math.min(timeLeft(timer, now), timer.leftMs) : 0;
  const recordRef = useRef(record.mutate);
  useEffect(() => {
    recordRef.current = record.mutate;
  });

  const save = useCallback((next: Timer | null) => {
    if (next) localStorage.setItem(TIMER_KEY, JSON.stringify(next));
    else localStorage.removeItem(TIMER_KEY);
    setTimer(next);
  }, []);

  useEffect(() => {
    const sync = () => setTimer(stored(userId));
    window.addEventListener('storage', sync);
    return () => window.removeEventListener('storage', sync);
  }, [userId]);

  const log = useCallback((done: Timer, minutes: number) => {
    if (done.phase !== 'focus' || minutes < 1) return;
    recordRef.current({ taskId: done.taskId, minutes, day: isoDate(new Date(done.endsAt ?? Date.now())) });
  }, []);

  // A timer that ran out, possibly while the page was closed.
  useEffect(() => {
    if (timer?.endsAt == null) return;
    const finish = () => {
      // Another tab may have handled it already.
      if (stored(userId)?.endsAt !== timer.endsAt) return;
      save(timer.phase === 'focus'
        ? { ...startTimer({ ...timer, phase: 'break' }, BREAK_MINUTES, Date.now()), endsAt: null }
        : null);
      log(timer, Math.round(timer.totalMs / 60_000));
      chime();
      if (typeof Notification !== 'undefined' && Notification.permission === 'granted') {
        new Notification(t(timer.phase === 'focus' ? 'focus.done' : 'focus.breakDone'), { body: timer.title });
      }
    };
    const timeout = window.setTimeout(finish, Math.max(0, timer.endsAt - Date.now()));
    return () => window.clearTimeout(timeout);
  }, [timer, userId, save, log, t]);

  const audible = running && timer.phase === 'focus' ? sound : 'off';
  useEffect(() => {
    playSound(audible, volume);
    return stopSound;
  }, [audible, volume]);

  const stop = useCallback(() => {
    const current = stored(userId);
    if (!current) return;
    save(null);
    log({ ...current, endsAt: null, leftMs: timeLeft(current, Date.now()) }, spentMinutes(current, Date.now()));
  }, [userId, save, log]);

  const focus = useMemo<Focus>(() => ({
    start: (task) => {
      stop();
      save(startTimer(
        { userId, taskId: task?.id ?? null, title: task?.title ?? '', phase: 'focus' },
        task?.durationMinutes ?? DEFAULT_FOCUS_MINUTES,
        Date.now(),
      ));
    },
  }), [userId, save, stop]);

  return (
    <FocusContext value={focus}>
      {children}
      {timer && (
        <section className="focus-bar glass" aria-label={t('focus.title')}>
          <div className="focus-ring" style={{ '--done': 1 - left / timer.totalMs } as React.CSSProperties}>
            <span role="timer">{clock(left)}</span>
          </div>
          <div className="focus-text">
            <strong>{t(timer.phase === 'focus' ? 'focus.title' : 'focus.break')}</strong>
            {timer.title && <span className="muted small">{timer.title}</span>}
          </div>
          <button type="button" className="icon" aria-label={t(running ? 'focus.pause' : 'focus.resume')}
            onClick={() => save(running ? pause(timer, Date.now()) : resume(timer, Date.now()))}>
            {running ? <Pause size={18} /> : <Play size={18} />}
          </button>
          <button type="button" className="icon" aria-label={t('focus.stop')} onClick={stop}>
            <Square size={16} />
          </button>
          {timer.phase === 'focus' && (
            <div className="focus-sound">
              <Select label={t('focus.sound')} value={sound}
                onChange={(value) => { localStorage.setItem(SOUND_KEY, value); setSound(value as Sound); }}
                options={SOUNDS.map((id) => ({ id, label: t(`sound.${id}`) }))} />
              {sound !== 'off' && (
                <input type="range" min="0.05" max="1" step="0.05" value={volume} aria-label={t('focus.volume')}
                  onChange={(e) => setVolume(Number(e.target.value))} />
              )}
            </div>
          )}
        </section>
      )}
    </FocusContext>
  );
}
