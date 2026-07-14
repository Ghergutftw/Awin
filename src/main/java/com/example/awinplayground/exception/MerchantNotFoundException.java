package com.example.awinplayground.exception;

public class MerchantNotFoundException extends RuntimeException {

    public MerchantNotFoundException(Long merchantId) {
        super("Merchant %d not found".formatted(merchantId));
    }
}
