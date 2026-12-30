package io.github.tranvanmanh9325.todolist.user;

public record UserDto(Long id, String name, String email, String avatarUrl, boolean hasPassword) {
  public static UserDto of(User user) {
    return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getAvatarUrl(),
        user.getPasswordHash() != null);
  }
}
