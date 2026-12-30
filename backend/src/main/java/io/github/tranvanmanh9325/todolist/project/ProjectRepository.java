package io.github.tranvanmanh9325.todolist.project;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
  List<Project> findByUserIdOrderById(Long userId);
  Optional<Project> findByIdAndUserId(Long id, Long userId);
  boolean existsByIdAndUserId(Long id, Long userId);
}
