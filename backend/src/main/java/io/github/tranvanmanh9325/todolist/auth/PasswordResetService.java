package io.github.tranvanmanh9325.todolist.auth;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.common.Tokens;
import io.github.tranvanmanh9325.todolist.user.User;
import io.github.tranvanmanh9325.todolist.user.UserRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** email -> 6-digit code -> single-use reset token -> new password. */
@Service
public class PasswordResetService {

  private static final Duration TTL = Duration.ofMinutes(10);
  private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
  private static final int MAX_ATTEMPTS = 5;

  private final PasswordResetRepository resets;
  private final RefreshTokenRepository refreshTokens;
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final Mailer mailer;

  PasswordResetService(PasswordResetRepository resets, RefreshTokenRepository refreshTokens,
      UserRepository users, PasswordEncoder encoder, Mailer mailer) {
    this.resets = resets;
    this.refreshTokens = refreshTokens;
    this.users = users;
    this.encoder = encoder;
    this.mailer = mailer;
  }

  @Transactional
  public void requestCode(String email, MailLanguage language) {
    users.findByEmail(email).ifPresent(user -> {
      Instant now = Instant.now();
      PasswordReset reset = resets.lockByUserId(user.getId()).orElseGet(() -> new PasswordReset(user.getId()));
      if (reset.getSentAt() != null && reset.getSentAt().plus(RESEND_COOLDOWN).isAfter(now)) {
        return;
      }
      String code = Tokens.sixDigitCode();
      reset.issueCode(encoder.encode(code), now, now.plus(TTL));
      resets.save(reset);
      mailer.sendResetCode(user.getEmail(), code, language);
    });
  }

  // noRollbackFor keeps the failed-attempt counter when the guess is rejected.
  @Transactional(noRollbackFor = ApiException.class)
  public String verifyCode(String email, String code) {
    ApiException invalid = ApiException.badRequest("CODE_INVALID", "Invalid or expired code");
    PasswordReset reset = users.findByEmail(email)
        .flatMap(user -> resets.lockByUserId(user.getId()))
        .orElseThrow(() -> invalid);
    if (reset.getCodeHash() == null || reset.getAttempts() >= MAX_ATTEMPTS
        || reset.getExpiresAt().isBefore(Instant.now())) {
      throw invalid;
    }
    reset.recordAttempt();
    if (!encoder.matches(code, reset.getCodeHash())) {
      throw invalid;
    }
    String token = Tokens.random();
    reset.exchangeForToken(Tokens.sha256(token), Instant.now().plus(TTL));
    return token;
  }

  @Transactional
  public void reset(String token, String newPassword) {
    ApiException invalid = ApiException.badRequest("RESET_TOKEN_INVALID", "Start the password reset again");
    PasswordReset reset = resets.findByResetTokenHash(Tokens.sha256(token))
        .filter(r -> r.getExpiresAt().isAfter(Instant.now()))
        .orElseThrow(() -> invalid);
    User user = users.findById(reset.getUserId()).orElseThrow(() -> invalid);
    user.setPasswordHash(encoder.encode(newPassword));
    user.markEmailVerified();
    resets.delete(reset);
    refreshTokens.deleteByUserId(user.getId());
  }
}
