package com.example.demo.service;

import com.example.demo.dto.todo.CreateTodoRequest;
import com.example.demo.dto.todo.UpdateTodoRequest;
import com.example.demo.entity.Todo;
import com.example.demo.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public Todo createTodo(CreateTodoRequest request) {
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

        todo.setCompleted(false);
        return todoRepository.save(todo);
    }

    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    public Optional<Todo> getTodoById(Long id) {
        return todoRepository.findById(id);
    }

    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
    }

    public Optional<Todo> updateTodo(Long id, UpdateTodoRequest request) {
        return todoRepository.findById(id)
                .map(todo -> {
                    if (request.completed() != null) {
                        todo.setCompleted(request.completed());
                    }

                    return todoRepository.save(todo);
                });
    }
}
