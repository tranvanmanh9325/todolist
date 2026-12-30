import { describe, expect, it } from 'vitest';
import { clock, countdown, pause, resume, spentMinutes, startTimer, timeLeft } from './focus';

const minute = 60_000;

describe('focus timer', () => {
  const timer = startTimer({ userId: 1, taskId: null, title: '', phase: 'focus' }, 25, 0);

  it('does not count the time it was paused', () => {
    const paused = pause(timer, 10 * minute);
    expect(timeLeft(paused, 60 * minute)).toBe(15 * minute);
    const resumed = resume(paused, 60 * minute);
    expect(timeLeft(resumed, 65 * minute)).toBe(10 * minute);
    expect(spentMinutes(resumed, 65 * minute)).toBe(15);
  });

  it('never goes below zero or records more than planned', () => {
    expect(timeLeft(timer, 99 * minute)).toBe(0);
    expect(spentMinutes(timer, 99 * minute)).toBe(25);
  });

  it('formats the clock', () => {
    expect(clock(25 * minute)).toBe('25:00');
    expect(clock(64 * minute + 500)).toBe('1:04:01');
  });
});

describe('countdown', () => {
  const now = new Date(2026, 11, 30, 9, 0);

  it('picks a unit that fits the distance', () => {
    expect(countdown('2026-12-30', '09:45', 'en', now)).toBe('in 45 minutes');
    expect(countdown('2026-12-30', '07:00', 'en', now)).toBe('2 hours ago');
    expect(countdown('2027-01-05', '09:00', 'en', now)).toBe('in 6 days');
    expect(countdown('2027-01-02', null, 'en', now)).toBe('in 3 days');
    expect(countdown('2026-12-30', null, 'en', now)).toBeNull();
  });
});
