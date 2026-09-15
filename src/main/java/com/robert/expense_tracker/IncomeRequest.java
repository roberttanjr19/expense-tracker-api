package com.robert.expense_tracker;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

// What a client is allowed to SEND when creating or updating income.
//
// Note what is absent: there is no userId field. The owner is never taken from the request
// body, only from the verified JWT, so a client cannot file income under someone else's
// account by editing the JSON. That's the whole reason this DTO exists instead of accepting
// an Income entity directly.
public class IncomeRequest {

    // @Positive means strictly greater than zero, matching ExpenseRequest.amount. A 0.00
    // income isn't a real event - it's a typo or a placeholder - and allowing it would let
    // empty rows inflate the count in the monthly summary while adding nothing to the total.
    // Relax to @DecimalMin("0.0") if you ever need to record refunds or corrections.
    @NotNull(message = "amount is required")
    @Positive(message = "amount must be greater than zero")
    private BigDecimal amount;

    // @NotBlank rejects null, "" and "   " alike (unlike @NotNull, which would accept "  ").
    @NotBlank(message = "source is required")
    private String source;

    // Optional on purpose - no annotation at all. This is the one field where Income does
    // NOT mirror Expense, which requires a description.
    private String description;

    @NotNull(message = "incomeDate is required")
    private LocalDate incomeDate;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getIncomeDate() { return incomeDate; }
    public void setIncomeDate(LocalDate incomeDate) { this.incomeDate = incomeDate; }
}
