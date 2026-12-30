package io.github.tranvanmanh9325.todolist.task;

import static io.github.tranvanmanh9325.todolist.security.CurrentUser.id;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

  private final TaskService service;

  TaskController(TaskService service) {
    this.service = service;
  }

  @GetMapping
  List<TaskDto> list(@AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "false") boolean archived) {
    return service.list(id(jwt), archived);
  }

  @GetMapping("/{taskId}")
  TaskDto get(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    return service.get(id(jwt), taskId);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  TaskDto create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TaskRequest body) {
    return service.create(id(jwt), body);
  }

  @PutMapping("/{taskId}")
  TaskDto update(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId,
      @Valid @RequestBody TaskRequest body) {
    return service.update(id(jwt), taskId, body);
  }

  @PostMapping("/{taskId}/complete")
  TaskDto complete(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    return service.complete(id(jwt), taskId);
  }

  @PostMapping("/{taskId}/reopen")
  TaskDto reopen(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    return service.reopen(id(jwt), taskId);
  }

  @PostMapping("/{taskId}/archive")
  TaskDto archive(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    return service.archive(id(jwt), taskId, true);
  }

  @PostMapping("/{taskId}/unarchive")
  TaskDto unarchive(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    return service.archive(id(jwt), taskId, false);
  }

  @PostMapping("/{taskId}/duplicate")
  @ResponseStatus(HttpStatus.CREATED)
  TaskDto duplicate(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    return service.duplicate(id(jwt), taskId);
  }

  @DeleteMapping("/{taskId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    service.delete(id(jwt), taskId);
  }
}
