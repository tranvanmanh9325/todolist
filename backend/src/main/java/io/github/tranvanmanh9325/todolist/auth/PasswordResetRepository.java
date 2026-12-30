package io.github.tranvanmanh9325.todolist.auth;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {

  /** Row lock so parallel guesses cannot all read the same attempt counter. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from PasswordReset r where r.userId = :userId")
  Optional<PasswordReset> lockByUserId(Long userId);

  Optional<PasswordReset> findByResetTokenHash(String resetTokenHash);
}
