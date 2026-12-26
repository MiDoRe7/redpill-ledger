package com.midoredpill.ledger.dto;

import com.midoredpill.ledger.domain.Expense;

import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        String gameName,
        String itemName,
        int amount,
        String category,
        LocalDate paidDate
) {
    public static ExpenseResponse from(Expense expense){
        return new ExpenseResponse(
                expense.getId(),
                expense.getGameName(),
                expense.getItemName(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getPaidDate()
        );
    }
}
