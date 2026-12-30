package io.github.tranvanmanh9325.todolist.task;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record TaskDto(
    Long id, String title, String description, Long projectId, int priority,
    LocalDate dueDate, LocalTime dueTime, Integer durationMinutes, RepeatRule repeatRule,
    Integer reminderMinutes, Instant completedAt, Instant archivedAt, Instant createdAt, Instant updatedAt) {

  static TaskDto of(Task t) {
    return new TaskDto(t.getId(), t.getTitle(), t.getDescription(), t.getProjectId(), t.getPriority(),
        t.getDueDate(), t.getDueTime(), t.getDurationMinutes(), t.getRepeatRule(), t.getReminderMinutes(),
        t.getCompletedAt(), t.getArchivedAt(), t.getCreatedAt(), t.getUpdatedAt());
  }
}
