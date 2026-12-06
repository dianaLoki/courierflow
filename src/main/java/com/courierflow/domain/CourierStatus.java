package com.courierflow.domain;
/** Рабочее состояние курьера. */
public enum CourierStatus {
    /** Вне смены. */
    OFFLINE,
    /** Свободен. */
    AVAILABLE,
    /** Ожидает ответа на предложение. */
    RESERVED,
    /** Выполняет заказ. */
    BUSY
}
