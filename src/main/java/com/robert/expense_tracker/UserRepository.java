package com.robert.expense_tracker;

import org.springframework.data.jpa.repository.JpaRepository;

// By extending JpaRepository<User, Long>, this interface automatically
// gets save(), findAll(), findById(), deleteById(), and more — no code needed.
// User = the entity it manages; Long = the type of that entity's id.
public interface UserRepository extends JpaRepository<User, Long> {
}