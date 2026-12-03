package com.kroon.its.order.service.service;

import com.kroon.its.order.service.dto.ChangeOrderStatusRequest;

public interface OrderStatusService {

     void changeStatus(ChangeOrderStatusRequest request);
}

