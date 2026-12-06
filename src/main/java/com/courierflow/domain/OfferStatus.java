package com.courierflow.domain;
/** Результат предложения заказа. */
public enum OfferStatus {
    /** Ожидает ответа. */
    PENDING,
    /** Принято. */
    ACCEPTED,
    /** Отклонено. */
    REJECTED,
    /** Истекло. */
    EXPIRED,
    /** Отозвано. */
    CANCELLED
}
