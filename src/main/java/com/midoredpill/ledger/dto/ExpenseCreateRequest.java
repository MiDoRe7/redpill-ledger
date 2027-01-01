package com.midoredpill.ledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ExpenseCreateRequest(
        @NotBlank(message = "게임 이름은 필수입니다.")
        @Size(max = 50, message = "게임 이름은 50자 이하로 입력해 주세요.")
        String gameName, //게임 이름

        @NotBlank(message = "상품 이름은 필수입니다.")
        @Size(max = 100, message = "상품 이름은 100자 이하로 입력해 주세요.")
        String itemName, //상품 이름

        @Positive(message = "결제 금액은 0원보다 커야 합니다.")
        int amount, //금액

        @NotBlank(message = "상품 종류는 필수입니다.")
        @Size(max = 30, message = "상품 종류는 30자 이하로 입력해 주세요.")
        String category, //상품 종류

        @NotNull(message = "구매 일자는 필수입니다.")
        LocalDate paidDate //구매 일자
) {
}
