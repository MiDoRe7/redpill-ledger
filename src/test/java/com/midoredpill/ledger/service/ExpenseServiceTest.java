package com.midoredpill.ledger.service;

import com.midoredpill.ledger.dto.*;
import com.midoredpill.ledger.exception.ExpenseNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.midoredpill.ledger.dto.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@SpringBootTest
@Transactional
class ExpenseServiceTest {

    @Autowired
    private ExpenseService expenseService;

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

    @Test
    @DisplayName("게임별 총계")
    void getSummaryByGame(){
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 26)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 26)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 26)));

        // when
        List<GameExpenseSummary> result = expenseService.getSummaryByGame();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).gameName()).isEqualTo("원신");
        assertThat(result.get(0).totalAmount()).isEqualTo(17900L);
        assertThat(result.get(0).count()).isEqualTo(2L);
        assertThat(result.get(1).gameName()).isEqualTo("스타레일");
        assertThat(result.get(1).totalAmount()).isEqualTo(5900L);
        assertThat(result.get(1).count()).isEqualTo(1L);
    }

    @Test
    @DisplayName("유형별 총계")
    void getSummaryByCategory(){
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 26)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 26)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 26)));

        // when
        List<CategoryExpenseSummary> result = expenseService.getSummaryByCategory();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).category()).isEqualTo("패스");
        assertThat(result.get(0).totalAmount()).isEqualTo(12000L);
        assertThat(result.get(0).count()).isEqualTo(1L);
        assertThat(result.get(1).category()).isEqualTo("월정액");
        assertThat(result.get(1).totalAmount()).isEqualTo(11800L);
        assertThat(result.get(1).count()).isEqualTo(2L);
    }

    @Test
    @DisplayName("기간별 지출 조회는 해당 기간 내역만 최신순으로 반환한다")
    void getExpensesByPeriod() {
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 11, 20)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 10)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 25)));

        // when
        List<ExpenseResponse> result = expenseService.getExpensesByPeriod(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31)
        );

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).paidDate()).isEqualTo(LocalDate.of(2026, 12, 25));
        assertThat(result.get(1).paidDate()).isEqualTo(LocalDate.of(2026, 12, 10));
    }

    @Test
    @DisplayName("기간별 게임·카테고리 통계는 지정한 기간의 내역만 집계한다")
    void getSummaryByPeriod() {
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "11월 공월", 5900, "월정액", LocalDate.of(2026, 11, 15)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 10)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 20)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "12월 공월", 5900, "월정액", LocalDate.of(2026, 12, 25)));

        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 31);

        // when
        List<GameExpenseSummary> gameSummary = expenseService.getSummaryByGame(startDate, endDate);
        List<CategoryExpenseSummary> categorySummary = expenseService.getSummaryByCategory(startDate, endDate);

        // then
        assertThat(gameSummary).hasSize(2);
        assertThat(gameSummary.get(0).gameName()).isEqualTo("원신");
        assertThat(gameSummary.get(0).totalAmount()).isEqualTo(17900L);
        assertThat(gameSummary.get(0).count()).isEqualTo(2L);
        assertThat(gameSummary.get(1).gameName()).isEqualTo("스타레일");
        assertThat(gameSummary.get(1).totalAmount()).isEqualTo(5900L);
        assertThat(gameSummary.get(1).count()).isEqualTo(1L);

        assertThat(categorySummary).hasSize(2);
        assertThat(categorySummary.get(0).category()).isEqualTo("패스");
        assertThat(categorySummary.get(0).totalAmount()).isEqualTo(12000L);
        assertThat(categorySummary.get(0).count()).isEqualTo(1L);
        assertThat(categorySummary.get(1).category()).isEqualTo("월정액");
        assertThat(categorySummary.get(1).totalAmount()).isEqualTo(11800L);
        assertThat(categorySummary.get(1).count()).isEqualTo(2L);
    }

    @Test
    @DisplayName("잘못된 날짜 범위로 조회하면 예외가 발생한다")
    void invalidDateRangeThrowsException() {
        LocalDate start = LocalDate.of(2026, 12, 31);
        LocalDate end = LocalDate.of(2026, 12, 1);

        assertThatThrownBy(() -> expenseService.getExpensesByPeriod(start, end))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> expenseService.getExpensesByPeriod(end, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> expenseService.getSummaryByGame(start, end))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> expenseService.getSummaryByGame(end, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> expenseService.getSummaryByCategory(null, start))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("전체 지출을 페이징 및 최신순 정렬로 조회한다")
    void getExpensesWithPaging() {
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 1)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 10)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 20)));

        PageRequest firstPageRequest = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "paidDate"));
        PageRequest secondPageRequest = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "paidDate"));

        // when
        PageResponse<ExpenseResponse> firstPage = expenseService.getExpenses(null, firstPageRequest);
        PageResponse<ExpenseResponse> secondPage = expenseService.getExpenses(null, secondPageRequest);

        // then
        assertThat(firstPage.content()).hasSize(2);
        assertThat(firstPage.page()).isEqualTo(0);
        assertThat(firstPage.size()).isEqualTo(2);
        assertThat(firstPage.totalElements()).isEqualTo(3L);
        assertThat(firstPage.totalPages()).isEqualTo(2);
        assertThat(firstPage.hasNext()).isTrue();
        assertThat(firstPage.content().get(0).paidDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(firstPage.content().get(1).paidDate()).isEqualTo(LocalDate.of(2026, 12, 10));

        assertThat(secondPage.content()).hasSize(1);
        assertThat(secondPage.page()).isEqualTo(1);
        assertThat(secondPage.hasNext()).isFalse();
        assertThat(secondPage.content().get(0).paidDate()).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    @DisplayName("게임명 필터와 페이징을 함께 적용해 조회한다")
    void getExpensesWithGameFilterAndPaging() {
        // given
        expenseService.createExpense(new ExpenseCreateRequest("원신", "공월 축복", 5900, "월정액", LocalDate.of(2026, 12, 1)));
        expenseService.createExpense(new ExpenseCreateRequest("원신", "진주 기행", 12000, "패스", LocalDate.of(2026, 12, 15)));
        expenseService.createExpense(new ExpenseCreateRequest("스타레일", "열차 보급 허가증", 5900, "월정액", LocalDate.of(2026, 12, 20)));

        PageRequest pageRequest = PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "paidDate"));

        // when
        PageResponse<ExpenseResponse> result = expenseService.getExpenses("원신", pageRequest);

        // then
        assertThat(result.content()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(2L);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.hasNext()).isTrue();
        assertThat(result.content().get(0).paidDate()).isEqualTo(LocalDate.of(2026, 12, 15));
    }
}

