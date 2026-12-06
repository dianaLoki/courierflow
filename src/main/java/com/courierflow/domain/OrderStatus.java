package com.courierflow.domain;
/** Состояние доставки. */
public enum OrderStatus {
    /** Запланирована. */
    SCHEDULED,
    /** Поиск курьера. */
    SEARCHING_COURIER,
    /** Ожидание ответа. */
    AWAITING_ACCEPTANCE,
    /** Курьер назначен. */
    COURIER_ASSIGNED,
    /** Курьер едет к отправителю. */
    PICKING_UP,
    /** Посылка получена. */
    PICKED_UP,
    /** Посылка в пути. */
    IN_TRANSIT,
    /** Доставлена. */
    DELIVERED,
    /** Отменена. */
    CANCELLED,
    /** Неудачная доставка. */
    FAILED
}
