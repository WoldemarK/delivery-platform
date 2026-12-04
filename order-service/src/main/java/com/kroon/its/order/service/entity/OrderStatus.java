package com.kroon.its.order.service.entity;

public enum OrderStatus {

    NEW,
    PROCESSING,
    CONFIRMED,
    IN_DELIVERY,
    DELIVERY_FAILED,
    RETURNING,
    DELIVERED,
    CANCEL_REQUESTED,
    CANCELLED,
    RETURNED

    /*
    Статус  Значение
NEW Заказ создан и сохранён
PROCESSING  Выполняется Saga, ожидается создание доставки
CONFIRMED   Доставка создана, заказ подтверждён
IN_DELIVERY Заказ передан в доставку
DELIVERY_FAILED Попытка доставки завершилась неудачно
RETURNING   Заказ возвращается отправителю
DELIVERED   Заказ успешно доставлен
CANCEL_REQUESTED    Запрошена отмена заказа
CANCELLED   Заказ отменён
RETURNED    Заказ возвращён отправителю
     */
}
