package com.robert.expense_tracker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    // Spring builds this query automatically from the method name:
    List<Expense> findByUserId(Long userId);

    // Same idea, but with a date range baked into the method name. Spring Data turns this
    // into "WHERE user_id = ? AND expense_date BETWEEN ? AND ? ORDER BY expense_date ASC" -
    // a plain comparison against the raw expense_date column, so a B-tree index on that
    // column can be used directly (index range scan). If we instead filtered by something
    // like "YEAR(expense_date) = ? AND MONTH(expense_date) = ?", the database would have to
    // run that function on every row's expense_date before it could compare it, which means
    // it can't just walk a slice of the index - it typically has to scan every row instead.
    List<Expense> findByUserIdAndExpenseDateBetweenOrderByExpenseDateAsc(
            Long userId, LocalDate start, LocalDate end);

    // used to check whether a category is safe to delete
    long countByCategoryId(Long categoryId);

    // Real aggregation, done by the database: SUM + COUNT with GROUP BY year/month, scoped
    // to one user. YEAR(...) and MONTH(...) are Hibernate's portable date-extraction
    // functions - Hibernate translates them into the correct native SQL for whichever
    // dialect is active (H2 locally, PostgreSQL/Neon in production), so this one query runs
    // unchanged on both. The "SELECT NEW ..." constructor expression builds a
    // MonthlySummaryResponse directly from the aggregated columns - no Expense entities are
    // ever loaded for this endpoint.
    @Query("""
            SELECT new com.robert.expense_tracker.MonthlySummaryResponse(
                YEAR(e.expenseDate), MONTH(e.expenseDate), SUM(e.amount), COUNT(e)
            )
            FROM Expense e
            WHERE e.user.id = :userId
            GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate)
            ORDER BY YEAR(e.expenseDate) DESC, MONTH(e.expenseDate) DESC
            """)
    List<MonthlySummaryResponse> findMonthlySummariesByUserId(@Param("userId") Long userId);

    // Per-category spend for ONE calendar month, again aggregated by the database: one SUM
    // per category, never a list of expenses handed back to Java. Powers
    // GET /api/categories/budget-status.
    //
    // Note this filters on expense_date BETWEEN two bounds rather than YEAR(...)/MONTH(...),
    // for exactly the reason spelled out on the finder above: a raw column comparison can
    // range-scan an index, a function call on every row cannot. The caller works out the
    // first and last day of the month.
    //
    // Plain JPQL - SUM, GROUP BY and BETWEEN only - so it runs unchanged on H2 and on
    // PostgreSQL/Neon, with no dialect-specific date functions involved.
    @Query("""
            SELECT new com.robert.expense_tracker.CategorySpendRow(
                e.category.id, SUM(e.amount)
            )
            FROM Expense e
            WHERE e.user.id = :userId
              AND e.expenseDate BETWEEN :start AND :end
            GROUP BY e.category.id
            """)
    List<CategorySpendRow> findCategorySpendByUserIdAndMonth(@Param("userId") Long userId,
                                                             @Param("start") LocalDate start,
                                                             @Param("end") LocalDate end);
}
