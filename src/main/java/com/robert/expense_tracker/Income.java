package com.robert.expense_tracker;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Money coming IN, the mirror image of Expense. Deliberately kept as a standalone entity
// rather than a "negative expense": income has no category, it has a free-text source, and
// mixing the two would mean every expense query needed a "...and it's not really income"
// filter bolted onto it.
@Entity
@Table(name = "incomes")
public class Income {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)  // money: 10 digits, 2 after decimal
    private BigDecimal amount;

    // Free text the user types ("Salary", "Freelance", "Gift") - NOT a foreign key and NOT a
    // Category. Required, so nullable = false: an income with no stated source is unusable
    // when you come back to read your own history months later.
    @Column(nullable = false)
    private String source;

    // Optional note, e.g. "September paycheck". No nullable = false here, so the column
    // accepts NULL - this is the one field where Income intentionally differs from Expense,
    // which requires a description.
    private String description;

    @Column(name = "income_date", nullable = false)
    private LocalDate incomeDate;

    // THE RELATIONSHIP: many incomes belong to one user. Same mapping as Expense.user, and
    // the reason every query in IncomeService can be narrowed to one person.
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)   // creates the user_id foreign key column
    private User user;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // JPA requires a no-argument constructor to build entities when reading rows back.
    public Income() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getIncomeDate() { return incomeDate; }
    public void setIncomeDate(LocalDate incomeDate) { this.incomeDate = incomeDate; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
