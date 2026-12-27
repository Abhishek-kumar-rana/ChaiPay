package com.chaipay.exception;

public class MerchantNotFoundByIdException extends RuntimeException {
    public MerchantNotFoundByIdException(String message) {
        super(message);
    }
}
