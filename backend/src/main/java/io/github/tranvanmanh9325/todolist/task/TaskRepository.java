package io.github.tranvanmanh9325.todolist.task;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
  Optional<Task> findByIdAndUserId(Long id, Long userId);
  List<Task> findByUserIdAndArchivedAtIsNullOrderByPriorityAscIdAsc(Long userId);
  List<Task> findByUserIdAndArchivedAtIsNotNullOrderByArchivedAtDesc(Long userId);
}
