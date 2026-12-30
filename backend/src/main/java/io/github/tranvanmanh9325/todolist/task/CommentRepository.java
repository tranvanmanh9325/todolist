package io.github.tranvanmanh9325.todolist.task;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
  List<Comment> findByTaskIdOrderById(Long taskId);
  Optional<Comment> findByIdAndTaskId(Long id, Long taskId);
}
