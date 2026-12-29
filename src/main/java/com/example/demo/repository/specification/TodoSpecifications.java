package com.example.demo.repository.specification;

import com.example.demo.entity.Priority;
import com.example.demo.entity.Todo;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Locale;

/**
 * Reusable pieces of a Todo WHERE clause.
 *
 * <p>A method that receives no filter value returns {@link Specification#unrestricted()},
 * which contributes no predicate when composed with other specifications.</p>
 */
public final class TodoSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private TodoSpecifications() {
    }

    public static Specification<Todo> belongsToUser(Long userId) {
        return (root, query, cb) ->
                cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Todo> hasCompleted(Boolean completed) {
        if (completed == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.equal(root.get("completed"), completed);
    }

    public static Specification<Todo> hasPriority(Priority priority) {
        if (priority == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->
                cb.equal(root.get("priority"), priority);
    }

    public static Specification<Todo> matchesSearch(String search) {
        if (search == null || search.isBlank()) {
            return Specification.unrestricted();
        }

        String pattern = "%" + escapeLike(search.trim().toLowerCase(Locale.ROOT))
                + "%";

        return (root, query, cb) -> {
            var titleMatches = cb.like(
                    cb.lower(root.get("title")),
                    pattern,
                    LIKE_ESCAPE
            );
            var descriptionMatches = cb.like(
                    cb.lower(root.get("description")),
                    pattern,
                    LIKE_ESCAPE
            );

            // Tags live in a separate collection table. EXISTS lets the database
            // stop at the first matching tag and avoids duplicate Todo rows.
            Subquery<String> matchingTag = query.subquery(String.class);
            Root<Todo> tagTodo = matchingTag.from(Todo.class);
            Join<Todo, String> tag = tagTodo.join("tags");

            matchingTag.select(tag)
                    .where(
                            cb.equal(tagTodo.get("id"), root.get("id")),
                            cb.like(cb.lower(tag), pattern, LIKE_ESCAPE)
                    );

            return cb.or(titleMatches, descriptionMatches, cb.exists(matchingTag));
        };
    }

    /**
     * Ordering-only specification: it adds ORDER BY to the data query and
     * returns no predicate. Pass it only to the data query, never to the count
     * query, so the count SQL does not contain an unnecessary ORDER BY.
     */
    public static Specification<Todo> orderByPriority(Sort.Direction direction) {
        return (root, query, cb) -> {
            CriteriaBuilder.Case<Integer> priorityCase = cb.selectCase();
            priorityCase
                    .when(cb.equal(root.get("priority"), Priority.HIGH), 0)
                    .when(cb.equal(root.get("priority"), Priority.MEDIUM), 1);
            Expression<Integer> priorityRank = priorityCase.otherwise(2);

            Order primaryOrder = direction == Sort.Direction.DESC
                    ? cb.desc(priorityRank)
                    : cb.asc(priorityRank);

            query.orderBy(List.of(primaryOrder, cb.asc(root.get("id"))));
            return null;
        };
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
