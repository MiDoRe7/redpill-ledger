package com.midoredpill.ledger.controller;

import com.midoredpill.ledger.service.ExpenseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.midoredpill.ledger.dto.PageResponse;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseService expenseService;

    @Test
    @DisplayName("지출 등록 시 필수 값이 비어 있거나 금액이 0 이하이면 400 에러를 반환한다")
    void createExpenseValidationFail() throws Exception {
        String invalidJson = """
                {
                    "gameName": " ",
                    "itemName": "",
                    "amount": 0,
                    "category": "",
                    "paidDate": null
                }
                """;

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("gameName")))
                .andExpect(jsonPath("$.message", containsString("itemName")))
                .andExpect(jsonPath("$.message", containsString("amount")))
                .andExpect(jsonPath("$.message", containsString("category")))
                .andExpect(jsonPath("$.message", containsString("paidDate")));
    }

    @Test
    @DisplayName("지출 수정 시 금액이 음수이거나 날짜가 누락되면 400 에러를 반환한다")
    void updateExpenseValidationFail() throws Exception {
        String invalidJson = """
                {
                    "gameName": "원신",
                    "itemName": "공월 축복",
                    "amount": -5900,
                    "category": "월정액"
                }
                """;

        mockMvc.perform(patch("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("amount")))
                .andExpect(jsonPath("$.message", containsString("paidDate")));
    }
    @Test
    @DisplayName("JSON 문법이나 날짜 형식이 잘못되면 400 에러를 반환한다")
    void invalidJsonReturnsBadRequest() throws Exception {
        String malformedJson = """
                {
                    "gameName": "원신",
                    "itemName": "공월 축복",
                    "amount": 5900,
                    "category": "월정액",
                    "paidDate": "2026-13-45"
                }
                """;

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("요청 본문 형식이 올바르지 않습니다. JSON 문법과 날짜 형식(yyyy-MM-dd)을 확인해 주세요."));
    }

    @Test
    @DisplayName("경로 변수의 타입이 일치하지 않으면 400 에러를 반환한다")
    void typeMismatchReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/expenses/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("요청 파라미터 형식이 올바르지 않습니다. (id)"));
    }

    @Test
    @DisplayName("필수 쿼리 파라미터가 누락되면 400 에러를 반환한다")
    void missingRequestParamReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/expenses/period")
                        .param("startDate", "2026-12-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("필수 요청 파라미터가 누락되었습니다. (endDate)"));
    }

    @Test
    @DisplayName("문자열 필드가 최대 길이를 초과하면 400 에러를 반환한다")
    void createExpenseSizeLimitFail() throws Exception {
        String overSizeJson = """
                {
                    "gameName": "%s",
                    "itemName": "%s",
                    "amount": 5900,
                    "category": "%s",
                    "paidDate": "2026-12-30"
                }
                """.formatted("a".repeat(51), "b".repeat(101), "c".repeat(31));

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overSizeJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("gameName")))
                .andExpect(jsonPath("$.message", containsString("itemName")))
                .andExpect(jsonPath("$.message", containsString("category")));
    }

    @Test
    @DisplayName("목록 조회 시 페이징 파라미터를 생략하면 기본값(size=10, paidDate DESC)이 적용된다")
    void getExpensesDefaultPageable() throws Exception {
        when(expenseService.getExpenses(isNull(), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0, false));

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.hasNext").value(false));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(expenseService).getExpenses(isNull(), captor.capture());

        Pageable captured = captor.getValue();
        assertThat(captured.getPageNumber()).isEqualTo(0);
        assertThat(captured.getPageSize()).isEqualTo(10);
        assertThat(captured.getSort().getOrderFor("paidDate")).isNotNull();
        assertThat(captured.getSort().getOrderFor("paidDate").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("목록 조회 시 game, page, size, sort 파라미터가 정상 바인딩된다")
    void getExpensesCustomPageable() throws Exception {
        when(expenseService.getExpenses(eq("원신"), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(), 1, 5, 6, 2, false));

        mockMvc.perform(get("/api/expenses")
                        .param("game", "원신")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "amount,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.hasNext").value(false));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(expenseService).getExpenses(eq("원신"), captor.capture());

        Pageable captured = captor.getValue();
        assertThat(captured.getPageNumber()).isEqualTo(1);
        assertThat(captured.getPageSize()).isEqualTo(5);
        assertThat(captured.getSort().getOrderFor("amount")).isNotNull();
        assertThat(captured.getSort().getOrderFor("amount").getDirection()).isEqualTo(Sort.Direction.ASC);
    }
}