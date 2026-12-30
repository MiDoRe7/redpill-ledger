package com.midoredpill.ledger.dto;

public record CategoryExpenseSummary(
        String category,
        Long totalAmount,
        Long count
) {
}
