package com.kroon.its.order.service.exception;

import com.kroon.its.order.service.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(String m1, String m2) {
        super(m1 + ": " + m2);
    }


}
