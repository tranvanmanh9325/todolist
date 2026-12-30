package io.github.tranvanmanh9325.todolist.focus;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {

  @Query("""
      select new io.github.tranvanmanh9325.todolist.focus.DailyFocus(f.day, sum(f.minutes), count(f))
      from FocusSession f where f.userId = :userId and f.day >= :from
      group by f.day order by f.day
      """)
  List<DailyFocus> daily(long userId, LocalDate from);
}
