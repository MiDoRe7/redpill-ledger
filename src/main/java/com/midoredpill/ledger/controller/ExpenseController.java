package com.midoredpill.ledger.controller;

import com.midoredpill.ledger.dto.*;
import com.midoredpill.ledger.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody ExpenseCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(request));
    }

    @GetMapping("/{id}")
    public ExpenseResponse getExpense(@PathVariable Long id) {
        return expenseService.getExpense(id);
    }

    @GetMapping
    public PageResponse<ExpenseResponse> getExpenses(@RequestParam(required = false) String game, @PageableDefault(size = 10, sort = "paidDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return expenseService.getExpenses(game, pageable);
    }

    @PatchMapping("/{id}")
    public ExpenseResponse updateExpense(@PathVariable Long id, @Valid @RequestBody ExpenseUpdateRequest request) {
        return expenseService.updateExpense(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/period")
    public List<ExpenseResponse> getExpensesByPeriod(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate
    ){
        return expenseService.getExpensesByPeriod(startDate, endDate);
    }

    @GetMapping("/summary/games")
    public ResponseEntity<List<GameExpenseSummary>> getSummaryByGame(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ){
        return ResponseEntity.ok(expenseService.getSummaryByGame(startDate, endDate));
    }

    @GetMapping("/summary/categories")
    public ResponseEntity<List<CategoryExpenseSummary>> getSummaryByCategory(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(expenseService.getSummaryByCategory(startDate, endDate));
    }
}