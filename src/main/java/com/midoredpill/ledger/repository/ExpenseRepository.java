package com.midoredpill.ledger.repository;

import com.midoredpill.ledger.domain.Expense;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ExpenseRepository {
    private final Map<Long, Expense> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public Expense save(Expense expense){
        Long id = sequence.incrementAndGet();
        expense.assignId(id); // id 부여
        store.put(id, expense);
        return expense;
    }

    public List<Expense> findAll(){
        return new ArrayList<>(store.values());
    }

    public Optional<Expense> findById(Long id){
        return Optional.ofNullable(store.get(id));
    }

    public List<Expense> findByGameName(String gameName){
        return store.values().stream()
                .filter(expense -> Objects.equals(expense.getGameName(), gameName))
                .toList();
    }

    public void deleteById(Long id){
        store.remove(id);
    }
}
