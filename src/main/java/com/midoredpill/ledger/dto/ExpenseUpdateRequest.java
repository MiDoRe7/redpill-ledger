package com.midoredpill.ledger.dto;

import java.time.LocalDate;

public record ExpenseUpdateRequest(
        String gameName, //게임 이름
        String itemName, //상품 이름
        int amount, //금액
        String category, //상품 종류
        LocalDate paidDate //구매 일자
) {
}
