package com.example.demo.dao;

import com.example.demo.entity.Todo;

import java.util.List;
import java.util.Optional;

public interface TodoDao {

    Todo save(Todo todo);

    List<Todo> findAllByUserId(Long userId);

    Optional<Todo> findByIdAndUserId(Long todoId, Long userId);

    void delete(Todo todo);
}
