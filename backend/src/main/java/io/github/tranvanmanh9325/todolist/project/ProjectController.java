package io.github.tranvanmanh9325.todolist.project;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projects")
@Transactional
public class ProjectController {

  record ProjectRequest(
      @NotBlank @Size(max = 100) String name,
      @NotNull @Pattern(regexp = "^#[0-9a-fA-F]{6}$") String color) {}

  record ProjectDto(Long id, String name, String color) {
    static ProjectDto of(Project p) {
      return new ProjectDto(p.getId(), p.getName(), p.getColor());
    }
  }

  private final ProjectRepository projects;

  ProjectController(ProjectRepository projects) {
    this.projects = projects;
  }

  @GetMapping
  List<ProjectDto> list(@AuthenticationPrincipal Jwt jwt) {
    return projects.findByUserIdOrderById(CurrentUser.id(jwt)).stream().map(ProjectDto::of).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  ProjectDto create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProjectRequest body) {
    return ProjectDto.of(projects.saveAndFlush(
        new Project(CurrentUser.id(jwt), body.name().strip(), body.color())));
  }

  @PutMapping("/{id}")
  ProjectDto update(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
      @Valid @RequestBody ProjectRequest body) {
    Project project = find(jwt, id);
    project.update(body.name().strip(), body.color());
    projects.flush();
    return ProjectDto.of(project);
  }

  /** Tasks in the project move back to the inbox. */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
    projects.delete(find(jwt, id));
  }

  private Project find(Jwt jwt, long id) {
    return projects.findByIdAndUserId(id, CurrentUser.id(jwt))
        .orElseThrow(() -> ApiException.notFound("Project"));
  }
}
