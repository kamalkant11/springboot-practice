package com.example.demo.dto.todo;

import com.example.demo.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateTodoRequest (
        @NotBlank(message = "Title is a required field.")
        String title,
        String description,
        LocalDate dueDate,

        @NotNull(message = "Priority is a required field.")
        Priority priority,
        List<String> tags
) {}

