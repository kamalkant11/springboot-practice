
package com.example.demo.mapper;

import com.example.demo.dto.todo.CreateTodoRequest;
import com.example.demo.dto.todo.TodoResponse;
import com.example.demo.dto.todo.UpdateTodoRequest;
import com.example.demo.entity.Todo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class TodoMapper {

    // Convert CreateTodoRequest into a new Todo entity
    public Todo toEntity(CreateTodoRequest request) {

        Todo todo = new Todo();

        todo.setTitle(request.title());
        todo.setDescription(request.description());
        todo.setDueDate(request.dueDate());
        todo.setPriority(request.priority());

        todo.setTags(
                request.tags() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(request.tags())
        );

        return todo;
    }

    // Update an existing Todo entity using UpdateTodoRequest
    public void updateEntity(
            UpdateTodoRequest request,
            Todo todo
    ) {

        todo.setTitle(request.title());
        todo.setDescription(request.description());
        todo.setDueDate(request.dueDate());
        todo.setPriority(request.priority());

        todo.setTags(
                request.tags() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(request.tags())
        );
    }

    // Convert Todo entity into TodoResponse
    public TodoResponse toResponse(Todo todo) {

        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted(),
                todo.getDueDate(),
                todo.getPriority(),
                todo.getTags()
        );
    }
}
