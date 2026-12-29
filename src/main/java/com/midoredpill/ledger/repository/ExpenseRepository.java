package com.midoredpill.ledger.repository;

import com.midoredpill.ledger.domain.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByGameName(String gameName);
}