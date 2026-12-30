package io.github.tranvanmanh9325.todolist.focus;

import static io.github.tranvanmanh9325.todolist.security.CurrentUser.id;

import io.github.tranvanmanh9325.todolist.task.TaskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/focus-sessions")
@Transactional
public class FocusController {

  record FocusRequest(Long taskId, @Min(1) @Max(1440) int minutes, @NotNull LocalDate day) {}

  private final FocusSessionRepository sessions;
  private final TaskService tasks;

  FocusController(FocusSessionRepository sessions, TaskService tasks) {
    this.sessions = sessions;
    this.tasks = tasks;
  }

  @GetMapping
  List<DailyFocus> daily(@AuthenticationPrincipal Jwt jwt, @RequestParam LocalDate from) {
    return sessions.daily(id(jwt), from);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  void record(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody FocusRequest body) {
    if (body.taskId() != null) {
      tasks.get(id(jwt), body.taskId());
    }
    sessions.save(new FocusSession(id(jwt), body.taskId(), body.minutes(), body.day()));
  }
}
