package com.example.demo.service;

import com.example.demo.dao.TodoDao;
import com.example.demo.dto.todo.CreateTodoRequest;
import com.example.demo.dto.todo.TodoResponse;
import com.example.demo.dto.todo.UpdateTodoRequest;
import com.example.demo.entity.Todo;
import com.example.demo.entity.User;
import com.example.demo.exception.AuthenticatedUserNotFoundException;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.mapper.TodoMapper;
import com.example.demo.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {
    private final TodoDao todoDao;
    private final UserRepository userRepository;
    private final TodoMapper todoMapper;

    public TodoService(TodoDao todoDao, UserRepository userRepository, TodoMapper todoMapper) {
        this.todoDao = todoDao;
        this.userRepository = userRepository;
        this.todoMapper = todoMapper;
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

    @Transactional
    public TodoResponse createTodo(CreateTodoRequest request) {
        Todo todo = todoMapper.toEntity(request);

        todo.setCompleted(false);
        todo.setUser(getAuthenticatedUser());

        Todo savedTodo = todoDao.save(todo);

        return todoMapper.toResponse(savedTodo);
    }

    public List<TodoResponse> getAllTodos() {

        return todoDao.findAllByUserId(getAuthenticatedUser().getId())
                .stream()
                .map(todoMapper::toResponse)
                .toList();
    }

    public TodoResponse getTodoById(Long id) {

        Todo todo = todoDao.findByIdAndUserId(
                id,
                getAuthenticatedUser().getId()
        ).orElseThrow(() ->
                new TodoNotFoundException("Todo not found.")
        );

        return todoMapper.toResponse(todo);
    }

    @Transactional
    public void deleteTodo(Long id) {

        Todo todo = todoDao.findByIdAndUserId(
                id,
                getAuthenticatedUser().getId()
        ).orElseThrow(() ->
                new TodoNotFoundException("Todo not found.")
        );

        todoDao.delete(todo);
    }

    @Transactional
    public TodoResponse toggleTodo(Long id) {

        Todo todo = todoDao.findByIdAndUserId(
                id,
                getAuthenticatedUser().getId()
        ).orElseThrow(() ->
                new TodoNotFoundException("Todo not found.")
        );

        todo.setCompleted(!todo.isCompleted());

        return todoMapper.toResponse(todoDao.save(todo));
    }

    @Transactional
    public TodoResponse updateTodo(Long id, UpdateTodoRequest request) {

        Todo todo = todoDao.findByIdAndUserId(
                id,
                getAuthenticatedUser().getId()
        ).orElseThrow(() ->
                new TodoNotFoundException("Todo not found.")
        );

        todoMapper.updateEntity(request, todo);

        Todo updatedTodo = todoDao.save(todo);

        return todoMapper.toResponse(updatedTodo);
    }
}
