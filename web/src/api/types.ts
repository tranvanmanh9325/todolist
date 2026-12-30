export type RepeatRule = 'NONE' | 'DAILY' | 'WEEKDAYS' | 'WEEKLY' | 'MONTHLY' | 'YEARLY';

export interface User {
  id: number;
  name: string;
  email: string;
  avatarUrl: string | null;
  hasPassword: boolean;
}

export interface Session {
  accessToken: string;
  expiresIn: number;
  user: User;
}

export interface TaskInput {
  title: string;
  description: string | null;
  projectId: number | null;
  priority: number;
  dueDate: string | null;
  dueTime: string | null;
  durationMinutes: number | null;
  repeatRule: RepeatRule;
  reminderMinutes: number | null;
}

export interface Task extends TaskInput {
  id: number;
  completedAt: string | null;
  archivedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface Project {
  id: number;
  name: string;
  color: string;
}

export interface DailyFocus {
  day: string;
  minutes: number;
  sessions: number;
}

export interface Comment {
  id: number;
  body: string;
  createdAt: string;
}
