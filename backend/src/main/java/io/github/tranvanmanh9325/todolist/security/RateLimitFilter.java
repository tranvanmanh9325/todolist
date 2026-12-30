package io.github.tranvanmanh9325.todolist.security;

import io.github.tranvanmanh9325.todolist.common.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Fixed-window, per-client limit on the public auth endpoints. State is in memory, so it applies per
 * instance; move it to a shared store before running more than one API replica.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

  private final Map<String, AtomicInteger> hits = new ConcurrentHashMap<>();
  private final int limit;

  public RateLimitFilter(AppProperties properties) {
    this.limit = properties.rateLimitPerMinute();
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getServletPath();
    return !"POST".equals(request.getMethod())
        || !path.startsWith("/api/v1/auth/")
        || path.endsWith("/refresh")
        || path.endsWith("/logout");
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    // X-Real-IP is overwritten by the bundled nginx; the API port is not published.
    String ip = request.getHeader("X-Real-IP");
    String key = (ip != null ? ip : request.getRemoteAddr()) + ' ' + request.getServletPath();
    if (hits.computeIfAbsent(key, k -> new AtomicInteger()).incrementAndGet() > limit) {
      response.setStatus(429);
      response.setHeader("Retry-After", "60");
      response.setContentType("application/problem+json");
      response.getWriter().write("{\"status\":429,\"code\":\"RATE_LIMITED\",\"detail\":\"Too many requests\"}");
      return;
    }
    chain.doFilter(request, response);
  }

  @Scheduled(fixedRate = 60_000)
  void reset() {
    hits.clear();
  }
}
