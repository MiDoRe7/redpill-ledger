package com.midoredpill.ledger.exception;

public record ErrorResponse(
        int status,
        String message
) {
}
