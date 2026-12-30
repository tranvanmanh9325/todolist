package io.github.tranvanmanh9325.todolist.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "password_resets")
public class PasswordReset {

  @Id
  private Long userId;

  private String codeHash;
  private int attempts;
  private Instant sentAt;
  private Instant expiresAt;

  @JdbcTypeCode(SqlTypes.CHAR)
  private String resetTokenHash;

  protected PasswordReset() {}

  PasswordReset(Long userId) {
    this.userId = userId;
  }

  void issueCode(String hash, Instant now, Instant expiry) {
    codeHash = hash;
    attempts = 0;
    sentAt = now;
    expiresAt = expiry;
    resetTokenHash = null;
  }

  void exchangeForToken(String tokenHash, Instant expiry) {
    codeHash = null;
    resetTokenHash = tokenHash;
    expiresAt = expiry;
  }

  void recordAttempt() { attempts++; }
  Long getUserId() { return userId; }
  String getCodeHash() { return codeHash; }
  int getAttempts() { return attempts; }
  Instant getSentAt() { return sentAt; }
  Instant getExpiresAt() { return expiresAt; }
}
