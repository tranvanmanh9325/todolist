package io.github.tranvanmanh9325.todolist.focus;

import java.time.LocalDate;

/** Focus time on one day. */
public record DailyFocus(LocalDate day, long minutes, long sessions) {}
