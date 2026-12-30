package io.github.tranvanmanh9325.todolist.focus;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "focus_sessions")
public class FocusSession {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private Long taskId;
  private int minutes;
  private LocalDate day;
  private Instant createdAt = Instant.now();

  protected FocusSession() {}

  FocusSession(Long userId, Long taskId, int minutes, LocalDate day) {
    this.userId = userId;
    this.taskId = taskId;
    this.minutes = minutes;
    this.day = day;
  }
}
