package io.github.tranvanmanh9325.todolist.task;

import java.time.DayOfWeek;
import java.time.LocalDate;

public enum RepeatRule {
  NONE, DAILY, WEEKDAYS, WEEKLY, MONTHLY, YEARLY;

  public LocalDate next(LocalDate from) {
    return switch (this) {
      case NONE -> from;
      case DAILY -> from.plusDays(1);
      case WEEKDAYS -> {
        LocalDate day = from.plusDays(1);
        while (day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY) {
          day = day.plusDays(1);
        }
        yield day;
      }
      case WEEKLY -> from.plusWeeks(1);
      case MONTHLY -> from.plusMonths(1);
      case YEARLY -> from.plusYears(1);
    };
  }
}
