package io.github.tranvanmanh9325.todolist.user;

/** Shared bean-validation pattern: 8-72 characters with lower case, upper case and a digit. */
public final class PasswordPolicy {
  public static final String REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,72}$";
  public static final String MESSAGE = "8-72 characters with upper case, lower case and a digit";

  private PasswordPolicy() {}
}
