
package com.example.demo.dao.impl;

import com.example.demo.dao.TodoDao;
import com.example.demo.entity.Todo;
import com.example.demo.repository.TodoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TodoDaoImpl implements TodoDao {

    private final TodoRepository todoRepository;

    public TodoDaoImpl(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public Todo save(Todo todo) {
        return todoRepository.save(todo);
    }

    @Override
    public List<Todo> findAllByUserId(Long userId) {
        return todoRepository.findAllByUserId(userId);
    }

    @Override
    public Optional<Todo> findByIdAndUserId(
            Long todoId,
            Long userId
    ) {
        return todoRepository.findByIdAndUserId(todoId, userId);
    }

    @Override
    public void delete(Todo todo) {
        todoRepository.delete(todo);
    }
}
