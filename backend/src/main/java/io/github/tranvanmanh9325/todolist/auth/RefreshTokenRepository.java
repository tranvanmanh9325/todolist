package io.github.tranvanmanh9325.todolist.auth;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

  /** Returns 1 only for the caller that actually removed the row, which makes rotation single-use. */
  @Modifying
  @Query("delete from RefreshToken t where t.tokenHash = :hash")
  int consume(String hash);

  @Modifying
  @Query("delete from RefreshToken t where t.userId = :userId")
  void deleteByUserId(Long userId);

  @Modifying
  @Query("delete from RefreshToken t where t.expiresAt < :now")
  void deleteExpired(Instant now);
}
