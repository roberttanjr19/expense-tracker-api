package com.robert.expense_tracker;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                          UserRepository userRepository,
                          CategoryRepository categoryRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public Expense createExpense(ExpenseRequest request, String userEmail) {
        // look up the logged-in user and the requested category; fail clearly if either is missing
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + request.getCategoryId()));

        // ownership check: this category must belong to the logged-in user
        if (!category.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Category not found with id " + request.getCategoryId());
        }

        Expense expense = new Expense();
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setUser(user);
        expense.setCategory(category);
        expense.setCreatedAt(LocalDateTime.now());
        return expenseRepository.save(expense);
    }

    public List<Expense> getExpensesForUser(String userEmail, Integer year, Integer month) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        // No filter supplied at all -> keep the old behaviour, every expense for this user.
        if (year == null && month == null) {
            return expenseRepository.findByUserId(user.getId());
        }

        // A month without a year (or vice versa) doesn't identify a real calendar month.
        if (year == null || month == null) {
            throw new InvalidExpenseFilterException("Both year and month must be provided together, or neither.");
        }

        if (month < 1 || month > 12) {
            throw new InvalidExpenseFilterException("month must be between 1 and 12");
        }

        if (year < 1900 || year > 2100) {
            throw new InvalidExpenseFilterException("year must be between 1900 and 2100");
        }

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth()); // last day of that month, leap years included

        return expenseRepository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateAsc(user.getId(), start, end);
    }

    public List<MonthlySummaryResponse> getMonthlySummariesForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        return expenseRepository.findMonthlySummariesByUserId(user.getId());
    }

    public Expense updateExpense(Long id, ExpenseRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id " + id));

        // ownership check: this expense must belong to the logged-in user
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Expense not found with id " + id);
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + request.getCategoryId()));

        // ownership check: this category must belong to the logged-in user
        if (!category.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Category not found with id " + request.getCategoryId());
        }

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setCategory(category);
        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id " + id));

        // ownership check: this expense must belong to the logged-in user
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Expense not found with id " + id);
        }

        expenseRepository.delete(expense);
    }
}