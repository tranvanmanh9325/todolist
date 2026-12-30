package io.github.tranvanmanh9325.todolist.project;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "projects")
public class Project {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;
  private String name;

  @JdbcTypeCode(SqlTypes.CHAR)
  private String color;

  private Instant createdAt = Instant.now();

  protected Project() {}

  Project(Long userId, String name, String color) {
    this.userId = userId;
    this.name = name;
    this.color = color;
  }

  public Long getId() { return id; }
  public String getName() { return name; }
  public String getColor() { return color; }

  void update(String name, String color) {
    this.name = name;
    this.color = color;
  }
}
