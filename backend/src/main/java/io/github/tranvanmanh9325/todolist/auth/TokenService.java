package io.github.tranvanmanh9325.todolist.auth;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.common.AppProperties;
import io.github.tranvanmanh9325.todolist.common.Tokens;
import io.github.tranvanmanh9325.todolist.user.User;
import io.github.tranvanmanh9325.todolist.user.UserDto;
import io.github.tranvanmanh9325.todolist.user.UserRepository;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TokenService {

  public record Session(String accessToken, long expiresIn, String refreshToken, UserDto user) {}

  private final JwtEncoder jwtEncoder;
  private final RefreshTokenRepository refreshTokens;
  private final UserRepository users;
  private final AppProperties properties;

  TokenService(JwtEncoder jwtEncoder, RefreshTokenRepository refreshTokens, UserRepository users,
      AppProperties properties) {
    this.jwtEncoder = jwtEncoder;
    this.refreshTokens = refreshTokens;
    this.users = users;
    this.properties = properties;
  }

  @Transactional
  public Session open(User user) {
    Instant now = Instant.now();
    JwtClaimsSet claims = JwtClaimsSet.builder()
        .subject(String.valueOf(user.getId()))
        .issuedAt(now)
        .expiresAt(now.plus(properties.jwt().accessTtl()))
        .build();
    String access = jwtEncoder
        .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
    String refresh = Tokens.random();
    refreshTokens.save(new RefreshToken(Tokens.sha256(refresh), user.getId(),
        now.plus(properties.jwt().refreshTtl())));
    return new Session(access, properties.jwt().accessTtl().toSeconds(), refresh, UserDto.of(user));
  }

  @Transactional
  public Session rotate(String refreshToken) {
    ApiException expired = ApiException.unauthorized("SESSION_EXPIRED", "Please sign in again");
    if (refreshToken == null || refreshToken.isBlank()) {
      throw expired;
    }
    String hash = Tokens.sha256(refreshToken);
    RefreshToken stored = refreshTokens.findById(hash).orElseThrow(() -> expired);
    Long userId = stored.getUserId();
    boolean valid = stored.getExpiresAt().isAfter(Instant.now());
    if (refreshTokens.consume(hash) != 1 || !valid) {
      throw expired;
    }
    return open(users.findById(userId).orElseThrow(() -> expired));
  }

  @Transactional
  public void revoke(String refreshToken) {
    if (refreshToken != null && !refreshToken.isBlank()) {
      refreshTokens.consume(Tokens.sha256(refreshToken));
    }
  }

  @Transactional
  public void revokeAll(Long userId) {
    refreshTokens.deleteByUserId(userId);
  }

  @Scheduled(fixedRate = 3_600_000)
  @Transactional
  public void purgeExpired() {
    refreshTokens.deleteExpired(Instant.now());
  }
}
