CREATE TABLE focus_sessions (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    task_id    BIGINT      REFERENCES tasks (id) ON DELETE SET NULL,
    minutes    INT         NOT NULL CHECK (minutes BETWEEN 1 AND 1440),
    -- The calendar date on the device that ran the timer, so statistics follow the reader's own days.
    day        DATE        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_focus_sessions_user_day ON focus_sessions (user_id, day);
