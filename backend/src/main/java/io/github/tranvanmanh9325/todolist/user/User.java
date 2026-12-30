package io.github.tranvanmanh9325.todolist.user;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;
  private String email;
  private String passwordHash;
  private String avatarUrl;
  private boolean emailVerified;
  private Instant createdAt = Instant.now();

  protected User() {}

  public User(String name, String email, String passwordHash, String avatarUrl) {
    this.name = name;
    this.email = email;
    this.passwordHash = passwordHash;
    this.avatarUrl = avatarUrl;
  }

  public Long getId() { return id; }
  public String getName() { return name; }
  public String getEmail() { return email; }
  public String getPasswordHash() { return passwordHash; }
  public String getAvatarUrl() { return avatarUrl; }
  public boolean isEmailVerified() { return emailVerified; }

  /**
   * Records proof that the caller controls this mailbox. A password set before that proof may belong
   * to someone who registered with another person's address, so the caller decides whether to keep it.
   */
  public void markEmailVerified() { this.emailVerified = true; }

  public void setName(String name) { this.name = name; }
  public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
  public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
