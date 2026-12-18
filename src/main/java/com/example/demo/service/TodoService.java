package com.example.demo.service;

import com.example.demo.dto.todo.CreateTodoRequest;
import com.example.demo.dto.todo.TodoResponse;
import com.example.demo.dto.todo.UpdateTodoRequest;
import com.example.demo.entity.Todo;
import com.example.demo.entity.User;
import com.example.demo.exception.AuthenticatedUserNotFoundException;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.repository.TodoRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public TodoService(TodoRepository todoRepository, UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {
            throw new InsufficientAuthenticationException(
                    "Authentication is required."
            );
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AuthenticatedUserNotFoundException(
                                "Authenticated user was not found."
                        )
                );
    }

    private TodoResponse mapToResponse(Todo todo) {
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

    @Transactional
    public TodoResponse createTodo(CreateTodoRequest request) {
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
        todo.setUser(getAuthenticatedUser());

        Todo savedTodo = todoRepository.save(todo);

        return mapToResponse(savedTodo);
    }

    public List<TodoResponse> getAllTodos() {
        return todoRepository.findAllByUserId(getAuthenticatedUser().getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TodoResponse getTodoById(Long id) {
        Todo todo = todoRepository.findByIdAndUserId(
                id, getAuthenticatedUser().getId()
        ).orElseThrow(() -> new TodoNotFoundException("Todo not found."));

        return mapToResponse(todo);
    }

    @Transactional
    public void deleteTodo(Long id) {
        Todo todo = todoRepository.findByIdAndUserId(
                id,
                getAuthenticatedUser().getId()
        ).orElseThrow(() ->
                new TodoNotFoundException("Todo not found.")
        );

        todoRepository.delete(todo);
    }

    @Transactional
    public TodoResponse toggleTodo(Long id) {
        Todo todo = todoRepository.findByIdAndUserId(
                id, getAuthenticatedUser().getId()
        ).orElseThrow(() -> new TodoNotFoundException("Todo not found."));

        todo.setCompleted(!todo.isCompleted());

        return mapToResponse(todoRepository.save(todo));
    }

    @Transactional
    public TodoResponse updateTodo(Long id, UpdateTodoRequest request) {
        Todo todo = todoRepository.findByIdAndUserId(id, getAuthenticatedUser().getId())
                .orElseThrow(() -> new TodoNotFoundException("Todo not found"));

        todo.setTitle(request.title());
        todo.setDescription(request.description());
        todo.setDueDate(request.dueDate());
        todo.setPriority(request.priority());
        todo.setTags(
                request.tags() != null
                        ? request.tags()
                        : new ArrayList<>()
        );

        Todo updatedTodo = todoRepository.save(todo);

        return mapToResponse(updatedTodo);
    }
}
