package com.robert.expense_tracker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    // Spring Data writes the SQL for these two from the method NAME alone - there is no
    // implementation to write, which is why the interface has no body.
    List<Income> findByUserId(Long userId);

    // "WHERE user_id = ? AND income_date BETWEEN ? AND ? ORDER BY income_date ASC".
    // A plain comparison against the raw income_date column, so a B-tree index on it can be
    // walked directly as a range. Compare this with the summary query below, which wraps the
    // column in YEAR()/MONTH() and therefore cannot use such an index - two different tools
    // for two different jobs.
    List<Income> findByUserIdAndIncomeDateBetweenOrderByIncomeDateAsc(
            Long userId, LocalDate start, LocalDate end);

    // Real aggregation, done by the database: SUM + COUNT with GROUP BY year/month, scoped to
    // one user. YEAR(...) and MONTH(...) are Hibernate's portable date-extraction functions -
    // Hibernate compiles them to the right native SQL for whichever dialect is active (H2
    // locally, PostgreSQL/Neon in production), so this one query runs unchanged on both.
    //
    // The "SELECT NEW ..." constructor expression builds an IncomeMonthlySummaryResponse
    // straight from the aggregated columns, so no Income entities are loaded for this endpoint.
    //
    // Trade-off worth knowing: because YEAR()/MONTH() are applied per row, the database has
    // to evaluate them on every one of this user's incomes and cannot use an index on
    // income_date. That's fine at personal-finance scale, and it matches how the expense
    // summary already works.
    @Query("""
            SELECT new com.robert.expense_tracker.IncomeMonthlySummaryResponse(
                YEAR(i.incomeDate), MONTH(i.incomeDate), SUM(i.amount), COUNT(i)
            )
            FROM Income i
            WHERE i.user.id = :userId
            GROUP BY YEAR(i.incomeDate), MONTH(i.incomeDate)
            ORDER BY YEAR(i.incomeDate) DESC, MONTH(i.incomeDate) DESC
            """)
    List<IncomeMonthlySummaryResponse> findMonthlySummariesByUserId(@Param("userId") Long userId);
}
