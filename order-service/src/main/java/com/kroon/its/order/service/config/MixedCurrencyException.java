package com.kroon.its.order.service.config;

public class MixedCurrencyException extends  RuntimeException {

    public MixedCurrencyException(String message) {
        super(message);
    }
}
