package com.midoredpill.ledger.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String gameName;
    @Column(nullable = false)
    private String itemName;
    @Column(nullable = false)
    private int amount;
    @Column(nullable = false)
    private String category;
    @Column(nullable = false)
    private LocalDate paidDate;

    public Expense(String gameName, String itemName, int amount, String category, LocalDate paidDate) {
        this.gameName = gameName;
        this.itemName = itemName;
        this.amount = amount;
        this.category = category;
        this.paidDate = paidDate;
    }

    protected Expense() {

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

//    public void assignId(Long id){  // DB가 ID를 자동으로 만들어주므로 삭제
//        if (this.id != null) {
//            throw new IllegalStateException("이미 ID가 부여된 지출 내역입니다.");
//        }
//        this.id = id;
//    }

    public void update(String gameName, String itemName, int amount, String category, LocalDate paidDate){
        this.gameName = gameName;
        this.itemName = itemName;
        this.amount = amount;
        this.category = category;
        this.paidDate = paidDate;
    }
}
