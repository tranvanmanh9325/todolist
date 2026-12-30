package io.github.tranvanmanh9325.todolist.user;

import io.github.tranvanmanh9325.todolist.auth.RefreshTokenRepository;
import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
@Transactional
public class UserController {

  record ProfileRequest(@NotBlank @Size(max = 100) String name) {}

  record PasswordRequest(
      String currentPassword,
      @NotBlank @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE) String newPassword) {}

  private final UserRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final PasswordEncoder encoder;

  UserController(UserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder encoder) {
    this.users = users;
    this.refreshTokens = refreshTokens;
    this.encoder = encoder;
  }

  @GetMapping
  UserDto me(@AuthenticationPrincipal Jwt jwt) {
    return UserDto.of(find(jwt));
  }

  @PatchMapping
  UserDto update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileRequest request) {
    User user = find(jwt);
    user.setName(request.name().strip());
    return UserDto.of(user);
  }

  /** Changes the password and signs out every other session. */
  @PutMapping("/password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void changePassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PasswordRequest request) {
    User user = find(jwt);
    if (user.getPasswordHash() != null
        && (request.currentPassword() == null
            || !encoder.matches(request.currentPassword(), user.getPasswordHash()))) {
      throw ApiException.badRequest("WRONG_PASSWORD", "Current password is incorrect");
    }
    user.setPasswordHash(encoder.encode(request.newPassword()));
    refreshTokens.deleteByUserId(user.getId());
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@AuthenticationPrincipal Jwt jwt) {
    users.delete(find(jwt));
  }

  private User find(Jwt jwt) {
    return users.findById(CurrentUser.id(jwt))
        .orElseThrow(() -> ApiException.unauthorized("SESSION_EXPIRED", "Account no longer exists"));
  }
}
