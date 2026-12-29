package com.example.demo.dao;

import com.example.demo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

public interface TodoDao {

    Todo save(Todo todo);

    List<Todo> findAllByUserId(Long userId);

    Page<Todo> findAll(
            Specification<Todo> querySpecification,
            Specification<Todo> countSpecification,
            Pageable pageable
    );

    Optional<Todo> findByIdAndUserId(Long todoId, Long userId);

    void delete(Todo todo);
}
