package com.midoredpill.ledger.controller;

import com.midoredpill.ledger.dto.*;
import com.midoredpill.ledger.service.ExpenseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@RequestBody ExpenseCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(request));
    }

    @GetMapping("/{id}")
    public ExpenseResponse getExpense(@PathVariable Long id) {
        return expenseService.getExpense(id);
    }

    @GetMapping
    public List<ExpenseResponse> getExpenses(@RequestParam(required = false) String game) {
        return expenseService.getExpenses(game);
    }

    @PatchMapping("/{id}")
    public ExpenseResponse updateExpense(@PathVariable Long id, @RequestBody ExpenseUpdateRequest request) {
        return expenseService.updateExpense(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary/games")
    public ResponseEntity<List<GameExpenseSummary>> getSummaryByGame() {
        return ResponseEntity.ok(expenseService.getSummaryByGame());
    }

    @GetMapping("/summary/categories")
    public ResponseEntity<List<CategoryExpenseSummary>> getSummaryByCategory() {
        return ResponseEntity.ok(expenseService.getSummaryByCategory());
    }
}