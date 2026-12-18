package com.example.demo.dto.todo;

import com.example.demo.entity.Priority;

import java.time.LocalDate;
import java.util.List;

public record TodoResponse(
        Long id,
        String title,
        String description,
        boolean completed,
        LocalDate dueDate,
        Priority priority,
        List<String> tags
) {}