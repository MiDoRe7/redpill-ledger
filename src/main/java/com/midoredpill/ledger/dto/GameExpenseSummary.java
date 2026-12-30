package com.midoredpill.ledger.dto;

public record GameExpenseSummary(
        String gameName,
        Long totalAmount,
        Long count
) {
}
