package com.kroon.its.order.service.service;

import com.kroon.its.order.service.command.ChangeOrderStatusCommand;

public interface OrderStatusService {

     void changeStatus(ChangeOrderStatusCommand command);
}

