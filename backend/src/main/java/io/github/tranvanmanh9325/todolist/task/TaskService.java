package io.github.tranvanmanh9325.todolist.task;

import io.github.tranvanmanh9325.todolist.common.ApiException;
import io.github.tranvanmanh9325.todolist.project.ProjectRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {

  private final TaskRepository tasks;
  private final ProjectRepository projects;

  TaskService(TaskRepository tasks, ProjectRepository projects) {
    this.tasks = tasks;
    this.projects = projects;
  }

  @Transactional(readOnly = true)
  public List<TaskDto> list(long userId, boolean archived) {
    List<Task> found = archived
        ? tasks.findByUserIdAndArchivedAtIsNotNullOrderByArchivedAtDesc(userId)
        : tasks.findByUserIdAndArchivedAtIsNullOrderByPriorityAscIdAsc(userId);
    return found.stream().map(TaskDto::of).toList();
  }

  @Transactional(readOnly = true)
  public TaskDto get(long userId, long id) {
    return TaskDto.of(find(userId, id));
  }

  public TaskDto create(long userId, TaskRequest request) {
    checkProject(userId, request.projectId());
    Task task = new Task(userId);
    task.apply(request);
    return save(task);
  }

  public TaskDto update(long userId, long id, TaskRequest request) {
    Task task = find(userId, id);
    checkProject(userId, request.projectId());
    task.apply(request);
    return save(task);
  }

  public TaskDto complete(long userId, long id) {
    Task task = find(userId, id);
    Task next = task.complete();
    if (next != null) {
      tasks.save(next);
    }
    return save(task);
  }

  public TaskDto reopen(long userId, long id) {
    Task task = find(userId, id);
    task.reopen();
    return save(task);
  }

  public TaskDto archive(long userId, long id, boolean archived) {
    Task task = find(userId, id);
    task.archive(archived);
    return save(task);
  }

  public TaskDto duplicate(long userId, long id) {
    return save(find(userId, id).copy());
  }

  public void delete(long userId, long id) {
    tasks.delete(find(userId, id));
  }

  private TaskDto save(Task task) {
    return TaskDto.of(tasks.saveAndFlush(task));
  }

  Task find(long userId, long id) {
    // Another user's id is reported as missing, so ids cannot be probed.
    return tasks.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Task"));
  }

  private void checkProject(long userId, Long projectId) {
    if (projectId != null && !projects.existsByIdAndUserId(projectId, userId)) {
      throw ApiException.badRequest("PROJECT_NOT_FOUND", "Project not found");
    }
  }
}
