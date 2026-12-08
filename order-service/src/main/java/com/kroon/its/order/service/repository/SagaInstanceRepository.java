package com.kroon.its.order.service.repository;

import com.kroon.its.order.service.entity.saga.SagaInstance;
import com.kroon.its.order.service.entity.saga.SagaType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SagaInstanceRepository extends JpaRepository<SagaInstance, UUID> {

    SagaInstance findByOrder_IdAndSagaType(UUID orderId, SagaType sagaType);
}
