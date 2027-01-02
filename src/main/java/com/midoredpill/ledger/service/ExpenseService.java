package com.midoredpill.ledger.service;

import com.midoredpill.ledger.domain.Expense;
import com.midoredpill.ledger.dto.*;
import com.midoredpill.ledger.exception.ExpenseNotFoundException;
import com.midoredpill.ledger.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ExpenseService {
    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository){
        this.expenseRepository = expenseRepository;
    }

    @Transactional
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

    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseUpdateRequest request){
        if(request.amount() <= 0) throw new IllegalArgumentException("결제 금액은 0원보다 커야 합니다.");
        Expense expense = expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.update(request.gameName(), request.itemName(), request.amount(), request.category(), request.paidDate());
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void deleteExpense(Long id){
        expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expenseRepository.deleteById(id);
    }

    public List<GameExpenseSummary> getSummaryByGame(){
        return getSummaryByGame(null, null);
    }

    public List<CategoryExpenseSummary> getSummaryByCategory(){
        return getSummaryByCategory(null, null);
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate){
        if(startDate == null || endDate == null) throw new IllegalArgumentException("시작일과 종료일을 모두 입력해야 합니다.");
        if(startDate.isAfter(endDate)) throw new IllegalArgumentException("시작일은 종료일보다 늦을 수 없습니다.");
    }

    public List<ExpenseResponse> getExpensesByPeriod(LocalDate startDate, LocalDate endDate){
        validateDateRange(startDate, endDate);

        List<Expense> expenses = expenseRepository.findByPaidDateBetweenOrderByPaidDateDesc(startDate, endDate);
        return expenses.stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    public List<GameExpenseSummary> getSummaryByGame(LocalDate startDate, LocalDate endDate){
        if(startDate == null && endDate == null){
            return expenseRepository.findSummaryByGame();
        }
        else{
            validateDateRange(startDate, endDate);
            return expenseRepository.findSummaryByGameBetween(startDate, endDate);
        }
    }

    public List<CategoryExpenseSummary> getSummaryByCategory(LocalDate startDate, LocalDate endDate){
        if(startDate == null && endDate == null){
            return expenseRepository.findSummaryByCategory();
        }
        else{
            validateDateRange(startDate, endDate);
            return expenseRepository.findSummaryByCategoryBetween(startDate, endDate);
        }
    }

    public PageResponse<ExpenseResponse> getExpenses(String gameName, Pageable pageable){
        Page<Expense> page;
        if(gameName == null || gameName.isBlank()){
            page = expenseRepository.findAll(pageable);
        }else{
            page = expenseRepository.findByGameName(gameName, pageable);
        }

        return PageResponse.from(page.map(ExpenseResponse::from));
    }
}
