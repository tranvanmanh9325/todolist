package io.github.tranvanmanh9325.todolist.task;

import static io.github.tranvanmanh9325.todolist.security.CurrentUser.id;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}/comments")
@Transactional
public class CommentController {

  record CommentRequest(@NotBlank @Size(max = 2000) String body) {}

  record CommentDto(Long id, String body, Instant createdAt) {
    static CommentDto of(Comment c) {
      return new CommentDto(c.getId(), c.getBody(), c.getCreatedAt());
    }
  }

  private final CommentRepository comments;
  private final TaskService tasks;

  CommentController(CommentRepository comments, TaskService tasks) {
    this.comments = comments;
    this.tasks = tasks;
  }

  @GetMapping
  List<CommentDto> list(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId) {
    tasks.find(id(jwt), taskId);
    return comments.findByTaskIdOrderById(taskId).stream().map(CommentDto::of).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  CommentDto create(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId,
      @Valid @RequestBody CommentRequest body) {
    tasks.find(id(jwt), taskId);
    return CommentDto.of(comments.save(new Comment(taskId, body.body().strip())));
  }

  @DeleteMapping("/{commentId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long taskId, @PathVariable long commentId) {
    tasks.find(id(jwt), taskId);
    comments.delete(comments.findByIdAndTaskId(commentId, taskId)
        .orElseThrow(() -> ApiException.notFound("Comment")));
  }
}
