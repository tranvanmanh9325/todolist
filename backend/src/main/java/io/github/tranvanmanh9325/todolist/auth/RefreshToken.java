package io.github.tranvanmanh9325.todolist.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

  @Id
  @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.CHAR)
  private String tokenHash;

  private Long userId;
  private Instant expiresAt;

  protected RefreshToken() {}

  RefreshToken(String tokenHash, Long userId, Instant expiresAt) {
    this.tokenHash = tokenHash;
    this.userId = userId;
    this.expiresAt = expiresAt;
  }

  Long getUserId() { return userId; }
  Instant getExpiresAt() { return expiresAt; }
}
