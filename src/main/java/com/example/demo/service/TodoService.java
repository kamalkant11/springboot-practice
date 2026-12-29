package com.example.demo.service;

import com.example.demo.dao.TodoDao;
import com.example.demo.dto.common.PageResponse;
import com.example.demo.dto.todo.CreateTodoRequest;
import com.example.demo.dto.todo.TodoResponse;
import com.example.demo.dto.todo.UpdateTodoRequest;
import com.example.demo.entity.Priority;
import com.example.demo.entity.Todo;
import com.example.demo.entity.User;
import com.example.demo.exception.AuthenticatedUserNotFoundException;
import com.example.demo.exception.InvalidQueryException;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.mapper.TodoMapper;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.specification.TodoSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class TodoService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_SEARCH_LENGTH = 200;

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

    @Transactional(readOnly = true)
    public PageResponse<TodoResponse> searchTodos(
            int page,
            int size,
            String search,
            String priority,
            String status,
            String sortBy,
            String direction
    ) {
        validatePagination(page, size);

        String normalizedSearch = normalizeSearch(search);
        Priority priorityFilter = parsePriority(priority);
        Boolean completedFilter = parseCompletedFilter(status);

        String normalizedSortBy = sortBy == null ? "dueDate" : sortBy.trim();
        Sort.Direction sortDirection = parseDirection(direction);
        Sort pageableSort = buildPageableSort(normalizedSortBy, sortDirection);

        Long userId = getAuthenticatedUser().getId();

        Specification<Todo> filters = TodoSpecifications
                .belongsToUser(userId)
                .and(TodoSpecifications.hasCompleted(completedFilter))
                .and(TodoSpecifications.hasPriority(priorityFilter))
                .and(TodoSpecifications.matchesSearch(normalizedSearch));

        // Priority needs a CASE expression in the data query. The count query
        // receives only the filters, so it stays simple and never gets ORDER BY.
        Specification<Todo> querySpecification = "priority".equals(normalizedSortBy)
                ? filters.and(TodoSpecifications.orderByPriority(sortDirection))
                : filters;

        Pageable pageable = PageRequest.of(page - 1, size, pageableSort);
        Page<Todo> todoPage = todoDao.findAll(
                querySpecification,
                filters,
                pageable
        );

        return PageResponse.from(todoPage.map(todoMapper::toResponse));
    }

    private void validatePagination(int page, int size) {
        if (page < 1) {
            throw new InvalidQueryException("page must be 1 or greater.");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidQueryException(
                    "size must be between 1 and " + MAX_PAGE_SIZE + "."
            );
        }
    }

    private String normalizeSearch(String search) {
        if (search == null) {
            return null;
        }

        String trimmed = search.trim();

        if (trimmed.isEmpty()) {
            return null;
        }

        if (trimmed.length() > MAX_SEARCH_LENGTH) {
            throw new InvalidQueryException(
                    "search must be " + MAX_SEARCH_LENGTH
                            + " characters or less."
            );
        }

        return trimmed;
    }

    private Priority parsePriority(String priority) {
        if (priority == null || priority.isBlank()) {
            return null;
        }

        return switch (priority.trim().toLowerCase(Locale.ROOT)) {
            case "low" -> Priority.LOW;
            case "medium" -> Priority.MEDIUM;
            case "high" -> Priority.HIGH;
            default -> throw new InvalidQueryException(
                    "priority must be one of: low, medium, high."
            );
        };
    }

    private Boolean parseCompletedFilter(String status) {
        String normalized = status == null
                ? "all"
                : status.trim().toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "all" -> null;
            case "active" -> false;
            case "completed" -> true;
            default -> throw new InvalidQueryException(
                    "status must be one of: all, active, completed."
            );
        };
    }

    private Sort.Direction parseDirection(String direction) {
        String normalizedDirection = direction == null
                ? "asc"
                : direction.trim().toLowerCase(Locale.ROOT);

        return switch (normalizedDirection) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new InvalidQueryException(
                    "direction must be either asc or desc."
            );
        };
    }

    private Sort buildPageableSort(String sortBy, Sort.Direction sortDirection) {
        return switch (sortBy) {
            // Ordering for priority is added to the Specification instead.
            case "priority" -> Sort.unsorted();
            case "dueDate" -> Sort.by(
                    new Sort.Order(sortDirection, "dueDate").nullsLast(),
                    Sort.Order.asc("id")
            );
            case "title" -> Sort.by(
                    new Sort.Order(sortDirection, "title"),
                    Sort.Order.asc("id")
            );
            default -> throw new InvalidQueryException(
                    "sortBy must be one of: dueDate, title, priority."
            );
        };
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
