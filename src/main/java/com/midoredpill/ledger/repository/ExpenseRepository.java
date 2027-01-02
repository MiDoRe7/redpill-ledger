package com.midoredpill.ledger.repository;

import com.midoredpill.ledger.domain.Expense;
import com.midoredpill.ledger.dto.CategoryExpenseSummary;
import com.midoredpill.ledger.dto.GameExpenseSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByGameName(String gameName);

    @Query("""
            SELECT new com.midoredpill.ledger.dto.GameExpenseSummary(
            e.gameName,
            SUM(e.amount),
            COUNT(e))
            FROM Expense e
            GROUP BY e.gameName
            ORDER BY SUM(e.amount) DESC
            """)
    List<GameExpenseSummary> findSummaryByGame();

    @Query("""
            SELECT new com.midoredpill.ledger.dto.CategoryExpenseSummary(
            e.category,
            SUM(e.amount),
            COUNT(e))
            FROM Expense e
            GROUP BY e.category
            ORDER BY SUM(e.amount) DESC
            """)
    List<CategoryExpenseSummary> findSummaryByCategory();

    List<Expense> findByPaidDateBetweenOrderByPaidDateDesc(LocalDate startDate, LocalDate endDate);

    @Query("""
                SELECT new com.midoredpill.ledger.dto.GameExpenseSummary(
                e.gameName,
                SUM(e.amount),
                COUNT(e)
                )
                FROM Expense e
                WHERE e.paidDate BETWEEN :startDate AND :endDate
                GROUP BY e.gameName
                ORDER BY SUM(e.amount) DESC
            """)
    List<GameExpenseSummary> findSummaryByGameBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT new com.midoredpill.ledger.dto.CategoryExpenseSummary(
            e.category,
            SUM(e.amount),
            COUNT(e)
        )
        FROM Expense e
        WHERE e.paidDate BETWEEN :startDate AND :endDate
        GROUP BY e.category
        ORDER BY SUM(e.amount) DESC
        """)
    List<CategoryExpenseSummary> findSummaryByCategoryBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    Page<Expense> findByGameName(String gameName, Pageable pageable);
}