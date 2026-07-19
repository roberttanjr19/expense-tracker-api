package com.robert.expense_tracker;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Spring builds this query automatically from the method name:
    List<Category> findByUserId(Long userId);

    // "IgnoreCase" makes the DB comparison case-insensitive: "food" matches "Food"
    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);
}