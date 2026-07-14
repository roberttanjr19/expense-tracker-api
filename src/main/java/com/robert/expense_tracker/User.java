package com.robert.expense_tracker;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.LocalDateTime;

@Entity                       // Marks this class as a database table
@Table(name = "users")        // Names the table "users" (User is a reserved word in some DBs)
public class User {

    @Id                                                 // This field is the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB auto-generates the id (1, 2, 3...)
    private Long id;

    @Column(nullable = false)                 // This column cannot be empty
    private String name;

    @Column(nullable = false, unique = true)  // Must be unique — no two users share an email
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // JPA requires a no-argument constructor
    public User() {
    }

    // Getters and setters — how other code reads and writes these fields
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}