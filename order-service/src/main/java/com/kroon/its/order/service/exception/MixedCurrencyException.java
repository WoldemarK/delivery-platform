package com.kroon.its.order.service.exception;

public class MixedCurrencyException extends  RuntimeException {

    public MixedCurrencyException(String message) {
        super(message);
    }
}
