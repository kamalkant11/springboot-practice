package com.example.demo.dto.todo;

import com.example.demo.entity.Priority;

import java.time.LocalDate;
import java.util.List;

public record CreateTodoRequest (
     String title,
     String description,
     LocalDate dueDate,
     Priority priority,
     List<String> tags
) {}

