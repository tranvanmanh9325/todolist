package io.github.tranvanmanh9325.todolist.auth;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.common.AppProperties;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

/** Verifies a Google Identity Services ID token against Google's published keys. */
@Component
public class GoogleIdTokenVerifier {

  public record GoogleProfile(String email, String name, String picture) {}

  private static final Set<String> ISSUERS = Set.of("https://accounts.google.com", "accounts.google.com");

  private final List<String> clientIds;
  private final NimbusJwtDecoder decoder =
      NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();

  GoogleIdTokenVerifier(AppProperties properties) {
    this.clientIds = properties.googleClientIds().stream().filter(id -> !id.isBlank()).toList();
  }

  public GoogleProfile verify(String idToken) {
    if (clientIds.isEmpty()) {
      throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "GOOGLE_DISABLED", "Google sign-in is not configured");
    }
    ApiException invalid = ApiException.unauthorized("GOOGLE_TOKEN_INVALID", "Invalid Google token");
    Jwt jwt;
    try {
      jwt = decoder.decode(idToken);
    } catch (JwtException e) {
      throw invalid;
    }
    String email = jwt.getClaimAsString("email");
    if (!ISSUERS.contains(jwt.getClaimAsString("iss"))
        || jwt.getAudience().stream().noneMatch(clientIds::contains)
        || !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))
        || email == null) {
      throw invalid;
    }
    return new GoogleProfile(email, jwt.getClaimAsString("name"), jwt.getClaimAsString("picture"));
  }
}
