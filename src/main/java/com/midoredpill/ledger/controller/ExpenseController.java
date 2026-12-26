package com.midoredpill.ledger.controller;

import com.midoredpill.ledger.dto.ExpenseCreateRequest;
import com.midoredpill.ledger.dto.ExpenseResponse;
import com.midoredpill.ledger.dto.ExpenseUpdateRequest;
import com.midoredpill.ledger.service.ExpenseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/api/expenses")
    public ResponseEntity<ExpenseResponse> createExpense(@RequestBody ExpenseCreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(request));
    }

    @GetMapping("/api/expenses/{id}")
    public ExpenseResponse getExpense(@PathVariable Long id){
        return expenseService.getExpense(id);
    }

    @GetMapping("/api/expenses")
    public List<ExpenseResponse> getExpenses(@RequestParam(required = false) String game){
        return expenseService.getExpenses(game);
    }

    @PatchMapping("/api/expenses/{id}")
    public ExpenseResponse updateExpense(@PathVariable Long id, @RequestBody ExpenseUpdateRequest request){
        return expenseService.updateExpense(id, request);
    }

    @DeleteMapping("/api/expenses/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id){
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}