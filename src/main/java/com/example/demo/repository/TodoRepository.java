package com.example.demo.repository;

import com.example.demo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TodoRepository
        extends JpaRepository<Todo, Long>, JpaSpecificationExecutor<Todo> {
    List<Todo> findAllByUserId(Long userId);

    Optional<Todo> findByIdAndUserId(Long todoId, Long userId);
}