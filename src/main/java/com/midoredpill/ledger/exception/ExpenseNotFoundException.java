package com.midoredpill.ledger.exception;

public class ExpenseNotFoundException extends RuntimeException {
    public ExpenseNotFoundException(Long id) {
        super("해당 지출 내역을 찾을 수 없습니다. id=" + id);
    }
}
