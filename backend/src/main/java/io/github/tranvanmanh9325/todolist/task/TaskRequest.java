package io.github.tranvanmanh9325.todolist.task;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

/** Full replacement of a task's editable fields; omitted optional fields are cleared. */
public record TaskRequest(
    @NotBlank @Size(max = 500) String title,
    @Size(max = 5000) String description,
    Long projectId,
    @Min(1) @Max(4) Integer priority,
    LocalDate dueDate,
    LocalTime dueTime,
    @Min(1) @Max(1440) Integer durationMinutes,
    RepeatRule repeatRule,
    @Min(0) @Max(40320) Integer reminderMinutes) {}
