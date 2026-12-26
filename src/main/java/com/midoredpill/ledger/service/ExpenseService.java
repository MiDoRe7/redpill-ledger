package com.midoredpill.ledger.service;

import com.midoredpill.ledger.domain.Expense;
import com.midoredpill.ledger.dto.ExpenseCreateRequest;
import com.midoredpill.ledger.dto.ExpenseResponse;
import com.midoredpill.ledger.dto.ExpenseUpdateRequest;
import com.midoredpill.ledger.exception.ExpenseNotFoundException;
import com.midoredpill.ledger.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository){
        this.expenseRepository = expenseRepository;
    }

    public ExpenseResponse createExpense(ExpenseCreateRequest request){
        if(request.amount() <=0){
            throw new IllegalArgumentException("결제 금액은 0원보다 커야 합니다.");
        }
        Expense expense = new Expense(request.gameName(), request.itemName(), request.amount(), request.category(), request.paidDate());
        Expense saved = expenseRepository.save(expense);
        return ExpenseResponse.from(saved);
    }

    public ExpenseResponse getExpense(Long id){
        return ExpenseResponse.from(expenseRepository.findById(id).orElseThrow(()-> new ExpenseNotFoundException(id)));
    }

    public List<ExpenseResponse> getExpenses(String gameName){
        List<Expense> expenses;
        if(gameName == null || gameName.isBlank()){
            expenses = expenseRepository.findAll();
        }
        else{
            expenses = expenseRepository.findByGameName(gameName);
        }

        return expenses.stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    public ExpenseResponse updateExpense(Long id, ExpenseUpdateRequest request){
        if(request.amount() <= 0) throw new IllegalArgumentException("결제 금액은 0원보다 커야 합니다.");
        Expense expense = expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.update(request.gameName(), request.itemName(), request.amount(), request.category(), request.paidDate());
        return ExpenseResponse.from(expense);
    }

    public void deleteExpense(Long id){
        expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expenseRepository.deleteById(id);
    }
}
