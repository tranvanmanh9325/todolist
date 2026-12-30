package io.github.tranvanmanh9325.todolist.common;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(
    Jwt jwt,
    boolean cookieSecure,
    String mailFrom,
    List<String> googleClientIds,
    int rateLimitPerMinute) {

  public record Jwt(String secret, Duration accessTtl, Duration refreshTtl) {}
}
