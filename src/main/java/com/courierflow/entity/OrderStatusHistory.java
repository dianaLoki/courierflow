package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Запись перехода состояния заказа. */
@Entity
@Table(name="order_status_history")
public class OrderStatusHistory {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Идентификатор заказа. */
    @Column(nullable=false)
    private Long orderId;
    /** Предыдущее состояние. */
    @Enumerated(EnumType.STRING) @Column(length=30)
    private OrderStatus oldStatus;
    /** Новое состояние. */
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30)
    private OrderStatus newStatus;
    /** Время перехода. */
    @Column(nullable=false)
    private Instant changedAt;
    /** Идентификатор инициатора, null для системы. */
    private Long changedBy;
    /** Создает пустую сущность для JPA. */
    public OrderStatusHistory() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает идентификатор заказа.
     *
     * @return идентификатор заказа
     */
    public Long getOrderId() { return orderId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор заказа
     */
    public void setOrderId(Long value) { this.orderId = value; }
    /**
     * Возвращает предыдущее состояние.
     *
     * @return предыдущее состояние
     */
    public OrderStatus getOldStatus() { return oldStatus; }
    /**
     * Устанавливает значение поля.
     * @param value предыдущее состояние
     */
    public void setOldStatus(OrderStatus value) { this.oldStatus = value; }
    /**
     * Возвращает новое состояние.
     *
     * @return новое состояние
     */
    public OrderStatus getNewStatus() { return newStatus; }
    /**
     * Устанавливает значение поля.
     * @param value новое состояние
     */
    public void setNewStatus(OrderStatus value) { this.newStatus = value; }
    /**
     * Возвращает время перехода.
     *
     * @return время перехода
     */
    public Instant getChangedAt() { return changedAt; }
    /**
     * Устанавливает значение поля.
     * @param value время перехода
     */
    public void setChangedAt(Instant value) { this.changedAt = value; }
    /**
     * Возвращает идентификатор инициатора, null для системы.
     *
     * @return идентификатор инициатора, null для системы
     */
    public Long getChangedBy() { return changedBy; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор инициатора, null для системы
     */
    public void setChangedBy(Long value) { this.changedBy = value; }
}
