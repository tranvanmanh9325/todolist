package io.github.tranvanmanh9325.todolist.auth;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.common.AppProperties;
import io.github.tranvanmanh9325.todolist.user.PasswordPolicy;
import io.github.tranvanmanh9325.todolist.user.User;
import io.github.tranvanmanh9325.todolist.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.WebUtils;

/**
 * Browsers send {@code X-Client: web} and receive the refresh token only as an HttpOnly cookie;
 * native apps receive it in the body and keep it in Keystore / Keychain.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  public static final String COOKIE = "refresh_token";
  private static final String COOKIE_PATH = "/api/v1/auth";

  record RegisterRequest(
      @NotBlank @Size(max = 100) String name,
      @NotBlank @Email @Size(max = 254) String email,
      @NotBlank @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE) String password) {}

  record LoginRequest(@NotBlank @Email String email, @NotBlank @Size(max = 72) String password) {}
  record GoogleRequest(@NotBlank String idToken) {}
  record RefreshRequest(String refreshToken) {}
  record EmailRequest(@NotBlank @Email String email) {}
  record VerifyRequest(@NotBlank @Email String email, @NotBlank @Pattern(regexp = "\\d{6}") String code) {}
  record VerifyResponse(String resetToken) {}
  record ResetRequest(
      @NotBlank String resetToken,
      @NotBlank @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE) String password) {}

  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final TokenService tokens;
  private final PasswordResetService passwordResets;
  private final GoogleIdTokenVerifier google;
  private final AppProperties properties;
  private final String dummyHash;

  AuthController(UserRepository users, PasswordEncoder encoder, TokenService tokens,
      PasswordResetService passwordResets, GoogleIdTokenVerifier google, AppProperties properties) {
    this.users = users;
    this.encoder = encoder;
    this.tokens = tokens;
    this.passwordResets = passwordResets;
    this.google = google;
    this.properties = properties;
    this.dummyHash = encoder.encode("timing-equaliser");
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  TokenService.Session register(@Valid @RequestBody RegisterRequest body,
      HttpServletRequest request, HttpServletResponse response) {
    String email = normalize(body.email());
    if (users.existsByEmail(email)) {
      throw ApiException.conflict("EMAIL_TAKEN", "Email is already registered");
    }
    User user = users.save(new User(body.name().strip(), email, encoder.encode(body.password()), null));
    return deliver(tokens.open(user), request, response);
  }

  @PostMapping("/login")
  TokenService.Session login(@Valid @RequestBody LoginRequest body,
      HttpServletRequest request, HttpServletResponse response) {
    User user = users.findByEmail(normalize(body.email())).orElse(null);
    // Always run one hash comparison so unknown emails are not distinguishable by timing.
    String hash = user != null && user.getPasswordHash() != null ? user.getPasswordHash() : dummyHash;
    if (!encoder.matches(body.password(), hash) || user == null || user.getPasswordHash() == null) {
      throw ApiException.unauthorized("BAD_CREDENTIALS", "Invalid email or password");
    }
    return deliver(tokens.open(user), request, response);
  }

  @PostMapping("/google")
  TokenService.Session google(@Valid @RequestBody GoogleRequest body,
      HttpServletRequest request, HttpServletResponse response) {
    var profile = google.verify(body.idToken());
    String email = normalize(profile.email());
    User user = users.findByEmail(email).orElseGet(() -> users.save(new User(
        profile.name() != null ? profile.name() : email, email, null, profile.picture())));
    if (!user.isEmailVerified()) {
      // Google proves ownership. Drop a password nobody has proven and end the sessions it opened.
      user.setPasswordHash(null);
      user.markEmailVerified();
      tokens.revokeAll(user.getId());
    }
    if (user.getAvatarUrl() == null && profile.picture() != null) {
      user.setAvatarUrl(profile.picture());
    }
    user = users.save(user);
    return deliver(tokens.open(user), request, response);
  }

  @PostMapping("/refresh")
  TokenService.Session refresh(@RequestBody(required = false) RefreshRequest body,
      HttpServletRequest request, HttpServletResponse response) {
    return deliver(tokens.rotate(presentedToken(body, request)), request, response);
  }

  @PostMapping("/logout")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void logout(@RequestBody(required = false) RefreshRequest body,
      HttpServletRequest request, HttpServletResponse response) {
    tokens.revoke(presentedToken(body, request));
    response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
  }

  @PostMapping("/password/forgot")
  @ResponseStatus(HttpStatus.ACCEPTED)
  void forgot(@Valid @RequestBody EmailRequest body,
      @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage) {
    passwordResets.requestCode(normalize(body.email()), MailLanguage.from(acceptLanguage));
  }

  @PostMapping("/password/verify")
  VerifyResponse verify(@Valid @RequestBody VerifyRequest body) {
    return new VerifyResponse(passwordResets.verifyCode(normalize(body.email()), body.code()));
  }

  @PostMapping("/password/reset")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void reset(@Valid @RequestBody ResetRequest body) {
    passwordResets.reset(body.resetToken(), body.password());
  }

  private static String normalize(String email) {
    return email.strip().toLowerCase(Locale.ROOT);
  }

  private static boolean isWeb(HttpServletRequest request) {
    return "web".equals(request.getHeader("X-Client"));
  }

  private String presentedToken(RefreshRequest body, HttpServletRequest request) {
    if (isWeb(request)) {
      var cookie = WebUtils.getCookie(request, COOKIE);
      return cookie == null ? null : cookie.getValue();
    }
    return body == null ? null : body.refreshToken();
  }

  private TokenService.Session deliver(TokenService.Session session,
      HttpServletRequest request, HttpServletResponse response) {
    if (!isWeb(request)) {
      return session;
    }
    response.addHeader(HttpHeaders.SET_COOKIE,
        cookie(session.refreshToken(), properties.jwt().refreshTtl()).toString());
    return new TokenService.Session(session.accessToken(), session.expiresIn(), null, session.user());
  }

  private ResponseCookie cookie(String value, Duration maxAge) {
    return ResponseCookie.from(COOKIE, value)
        .httpOnly(true)
        .secure(properties.cookieSecure())
        .sameSite("Strict")
        .path(COOKIE_PATH)
        .maxAge(maxAge)
        .build();
  }
}
