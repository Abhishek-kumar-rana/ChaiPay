package com.chaipay.exception;

public class MerchantAlreadyExistsException extends RuntimeException {

    public MerchantAlreadyExistsException(String message) {
        super(message);
    }
}