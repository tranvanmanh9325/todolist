package io.github.tranvanmanh9325.todolist.task;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "comments")
public class Comment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long taskId;
  private String body;
  private Instant createdAt = Instant.now();

  protected Comment() {}

  Comment(Long taskId, String body) {
    this.taskId = taskId;
    this.body = body;
  }

  Long getId() { return id; }
  String getBody() { return body; }
  Instant getCreatedAt() { return createdAt; }
}
