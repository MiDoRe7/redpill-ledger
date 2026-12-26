package com.midoredpill.ledger.domain;

import java.time.LocalDate;

public class Expense {
    private Long id;
    private String gameName;
    private String itemName;
    private int amount;
    private String category;
    private LocalDate paidDate;

    public Expense(String gameName, String itemName, int amount, String category, LocalDate paidDate) {
        this.gameName = gameName;
        this.itemName = itemName;
        this.amount = amount;
        this.category = category;
        this.paidDate = paidDate;
    }

    public Long getId() {
        return id;
    }

    public String getGameName() {
        return gameName;
    }

    public String getItemName() {
        return itemName;
    }

    public int getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public void assignId(Long id){
        if (this.id != null) {
            throw new IllegalStateException("이미 ID가 부여된 지출 내역입니다.");
        }
        this.id = id;
    }

    public void update(String gameName, String itemName, int amount, String category, LocalDate paidDate){
        this.gameName = gameName;
        this.itemName = itemName;
        this.amount = amount;
        this.category = category;
        this.paidDate = paidDate;
    }
}
