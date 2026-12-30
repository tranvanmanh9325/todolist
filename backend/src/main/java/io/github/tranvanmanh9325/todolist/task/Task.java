package io.github.tranvanmanh9325.todolist.task;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "tasks")
public class Task {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private Long projectId;
  private String title;
  private String description;
  private int priority = 4;
  private LocalDate dueDate;
  private LocalTime dueTime;
  private Integer durationMinutes;

  @Enumerated(EnumType.STRING)
  private RepeatRule repeatRule = RepeatRule.NONE;

  private Integer reminderMinutes;
  private boolean repeatSpawned;
  private Instant completedAt;
  private Instant archivedAt;
  private Instant createdAt = Instant.now();
  private Instant updatedAt = createdAt;

  @Version
  private long version;

  protected Task() {}

  Task(Long userId) {
    this.userId = userId;
  }

  void apply(TaskRequest request) {
    title = request.title().strip();
    description = request.description() == null || request.description().isBlank()
        ? null : request.description().strip();
    projectId = request.projectId();
    priority = request.priority() == null ? 4 : request.priority();
    dueDate = request.dueDate();
    // Time, repeat and reminder are meaningless without a date.
    dueTime = dueDate == null ? null : request.dueTime();
    durationMinutes = request.durationMinutes();
    repeatRule = dueDate == null || request.repeatRule() == null ? RepeatRule.NONE : request.repeatRule();
    reminderMinutes = dueTime == null ? null : request.reminderMinutes();
  }

  private TaskRequest toRequest(String newTitle, LocalDate date) {
    return new TaskRequest(newTitle, description, projectId, priority, date, dueTime,
        durationMinutes, repeatRule, reminderMinutes);
  }

  Task copy() {
    Task copy = new Task(userId);
    copy.apply(toRequest(title, dueDate));
    return copy;
  }

  /** Marks the task done and returns the next occurrence of a repeating task, once. */
  Task complete() {
    if (completedAt != null) {
      return null;
    }
    completedAt = Instant.now();
    if (repeatRule == RepeatRule.NONE || repeatSpawned || dueDate == null) {
      return null;
    }
    repeatSpawned = true;
    Task next = new Task(userId);
    next.apply(toRequest(title, repeatRule.next(dueDate)));
    return next;
  }

  void reopen() { completedAt = null; }
  void archive(boolean archived) { archivedAt = archived ? Instant.now() : null; }

  @PreUpdate
  void touch() { updatedAt = Instant.now(); }

  Long getId() { return id; }
  Long getProjectId() { return projectId; }
  String getTitle() { return title; }
  String getDescription() { return description; }
  int getPriority() { return priority; }
  LocalDate getDueDate() { return dueDate; }
  LocalTime getDueTime() { return dueTime; }
  Integer getDurationMinutes() { return durationMinutes; }
  RepeatRule getRepeatRule() { return repeatRule; }
  Integer getReminderMinutes() { return reminderMinutes; }
  Instant getCompletedAt() { return completedAt; }
  Instant getArchivedAt() { return archivedAt; }
  Instant getCreatedAt() { return createdAt; }
  Instant getUpdatedAt() { return updatedAt; }
}
