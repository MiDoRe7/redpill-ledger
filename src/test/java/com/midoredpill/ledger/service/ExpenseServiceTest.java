package com.midoredpill.ledger.service;

import com.midoredpill.ledger.dto.ExpenseCreateRequest;
import com.midoredpill.ledger.dto.ExpenseResponse;
import com.midoredpill.ledger.dto.ExpenseUpdateRequest;
import com.midoredpill.ledger.exception.ExpenseNotFoundException;
import com.midoredpill.ledger.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpenseServiceTest {

    private ExpenseRepository expenseRepository;
    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        expenseRepository = new ExpenseRepository();
        expenseService = new ExpenseService(expenseRepository);
    }

    @Test
    @DisplayName("결제 내역을 등록하면 ID가 부여되고 단건 조회로 찾을 수 있다")
    void createAndGetExpense() {
        // given
        ExpenseCreateRequest request = new ExpenseCreateRequest(
                "원신",
                "공월 축복",
                5900,
                "월정액",
                LocalDate.of(2026, 12, 26)
        );

        // when
        ExpenseResponse saved = expenseService.createExpense(request);
        ExpenseResponse found = expenseService.getExpense(saved.id());

        // then
        assertThat(saved.id()).isNotNull();
        assertThat(found.gameName()).isEqualTo("원신");
        assertThat(found.itemName()).isEqualTo("공월 축복");
        assertThat(found.amount()).isEqualTo(5900);
    }

    @Test
    @DisplayName("게임별 필터링 조회와 전체 조회가 정상 동작한다")
    void getExpenses() {
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 26)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 26)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 26)));

        // when
        List<ExpenseResponse> genshinExpenses = expenseService.getExpenses("원신");
        List<ExpenseResponse> allExpenses = expenseService.getExpenses(null);

        // then
        assertThat(genshinExpenses).hasSize(2);
        assertThat(allExpenses).hasSize(3);
    }

    @Test
    @DisplayName("결제 내역을 수정하면 변경된 내용이 반영된다")
    void updateExpense() {
        // given
        ExpenseResponse saved = expenseService.createExpense(
                new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 26))
        );
        ExpenseUpdateRequest request = new ExpenseUpdateRequest(
                "원신",
                "진주 기행",
                12000,
                "패스",
                LocalDate.of(2026, 12, 26)
        );

        // when
        ExpenseResponse updated = expenseService.updateExpense(saved.id(), request);
        ExpenseResponse found = expenseService.getExpense(saved.id());

        // then
        assertThat(updated.itemName()).isEqualTo("진주 기행");
        assertThat(found.itemName()).isEqualTo("진주 기행");
        assertThat(found.amount()).isEqualTo(12000);
        assertThat(found.category()).isEqualTo("패스");
    }

    @Test
    @DisplayName("결제 내역을 삭제하면 이후 조회 시 예외가 발생한다")
    void deleteExpense() {
        // given
        ExpenseResponse saved = expenseService.createExpense(
                new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 26))
        );

        // when
        expenseService.deleteExpense(saved.id());

        // then
        assertThatThrownBy(() -> expenseService.getExpense(saved.id()))
                .isInstanceOf(ExpenseNotFoundException.class);
    }

    @Test
    @DisplayName("0원 이하의 금액으로 등록하거나 수정하면 예외가 발생한다")
    void invalidAmountThrowsException() {
        // given
        ExpenseResponse saved = expenseService.createExpense(
                new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 26))
        );
        ExpenseCreateRequest invalidCreateRequest = new ExpenseCreateRequest(
                "원신",
                "잘못된 입력",
                0,
                "기타",
                LocalDate.of(2026, 12, 26)
        );
        ExpenseUpdateRequest invalidUpdateRequest = new ExpenseUpdateRequest(
                "원신",
                "잘못된 입력",
                -1000,
                "기타",
                LocalDate.of(2026, 12, 26)
        );

        // when & then
        assertThatThrownBy(() -> expenseService.createExpense(invalidCreateRequest))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> expenseService.updateExpense(saved.id(), invalidUpdateRequest))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("존재하지 않는 ID로 조회, 수정, 삭제 시 예외가 발생한다")
    void notFoundThrowsException() {
        // given
        ExpenseUpdateRequest request = new ExpenseUpdateRequest(
                "원신",
                "진주 기행",
                12000,
                "패스",
                LocalDate.of(2026, 12, 26)
        );

        // when & then
        assertThatThrownBy(() -> expenseService.getExpense(999L))
                .isInstanceOf(ExpenseNotFoundException.class);
        assertThatThrownBy(() -> expenseService.updateExpense(999L, request))
                .isInstanceOf(ExpenseNotFoundException.class);
        assertThatThrownBy(() -> expenseService.deleteExpense(999L))
                .isInstanceOf(ExpenseNotFoundException.class);
    }
}