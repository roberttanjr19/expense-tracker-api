package com.robert.expense_tracker;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;  // needed to turn the token's email into an owner

    public IncomeService(IncomeRepository incomeRepository, UserRepository userRepository) {
        this.incomeRepository = incomeRepository;
        this.userRepository = userRepository;
    }

    public Income createIncome(IncomeRequest request, String userEmail) {
        User user = requireUser(userEmail);

        Income income = new Income();
        income.setAmount(request.getAmount());
        income.setSource(request.getSource().trim());
        income.setDescription(request.getDescription());
        income.setIncomeDate(request.getIncomeDate());
        income.setUser(user);                       // owner comes from the TOKEN, never the body
        income.setCreatedAt(LocalDateTime.now());
        return incomeRepository.save(income);
    }

    public List<Income> getIncomeForUser(String userEmail, Integer year, Integer month) {
        User user = requireUser(userEmail);

        // No filter supplied at all -> every income for this user, mirroring GET /api/expenses.
        if (year == null && month == null) {
            return incomeRepository.findByUserId(user.getId());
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

        return incomeRepository.findByUserIdAndIncomeDateBetweenOrderByIncomeDateAsc(user.getId(), start, end);
    }

    public List<IncomeMonthlySummaryResponse> getMonthlySummariesForUser(String userEmail) {
        User user = requireUser(userEmail);

        return incomeRepository.findMonthlySummariesByUserId(user.getId());
    }

    public Income updateIncome(Long id, IncomeRequest request, String userEmail) {
        User user = requireUser(userEmail);
        Income income = requireOwnedIncome(id, user);

        income.setAmount(request.getAmount());
        income.setSource(request.getSource().trim());
        income.setDescription(request.getDescription());
        income.setIncomeDate(request.getIncomeDate());
        // createdAt is deliberately NOT touched: it records when the entry was first logged,
        // which an edit doesn't change. The same is true of the owner - an income can't be
        // handed to a different user by editing it.
        return incomeRepository.save(income);
    }

    public void deleteIncome(Long id, String userEmail) {
        User user = requireUser(userEmail);
        Income income = requireOwnedIncome(id, user);

        incomeRepository.delete(income);
    }

    private User requireUser(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + userEmail));
    }

    // Loads an income BY ID and refuses it unless the logged-in user owns it.
    //
    // Note that "someone else's income" throws the exact same exception, with the exact same
    // message, as "no such income". That is on purpose: if this returned 403 for one and 404
    // for the other, anyone could probe /api/income/1, /2, /3 and learn which ids exist on the
    // system just from which error came back. An identical 404 makes another user's row
    // indistinguishable from a row that never existed.
    private Income requireOwnedIncome(Long id, User user) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found with id " + id));

        if (!income.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Income not found with id " + id);
        }

        return income;
    }
}
