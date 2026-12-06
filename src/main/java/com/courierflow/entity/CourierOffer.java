package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Предложение заказа конкретному курьеру. */
@Entity
@Table(name="courier_offers")
public class CourierOffer {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Идентификатор заказа. */
    @Column(nullable=false)
    private Long orderId;
    /** Идентификатор курьера. */
    @Column(nullable=false)
    private Long courierId;
    /** Состояние предложения. */
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private OfferStatus status;
    /** Время отправки предложения. */
    @Column(nullable=false)
    private Instant createdAt;
    /** Срок ответа. */
    @Column(nullable=false)
    private Instant expiresAt;
    /** Время ответа. */
    private Instant respondedAt;
    /** Создает пустую сущность для JPA. */
    public CourierOffer() {}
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
     * Возвращает идентификатор курьера.
     *
     * @return идентификатор курьера
     */
    public Long getCourierId() { return courierId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор курьера
     */
    public void setCourierId(Long value) { this.courierId = value; }
    /**
     * Возвращает состояние предложения.
     *
     * @return состояние предложения
     */
    public OfferStatus getStatus() { return status; }
    /**
     * Устанавливает значение поля.
     * @param value состояние предложения
     */
    public void setStatus(OfferStatus value) { this.status = value; }
    /**
     * Возвращает время отправки предложения.
     *
     * @return время отправки предложения
     */
    public Instant getCreatedAt() { return createdAt; }
    /**
     * Устанавливает значение поля.
     * @param value время отправки предложения
     */
    public void setCreatedAt(Instant value) { this.createdAt = value; }
    /**
     * Возвращает срок ответа.
     *
     * @return срок ответа
     */
    public Instant getExpiresAt() { return expiresAt; }
    /**
     * Устанавливает значение поля.
     * @param value срок ответа
     */
    public void setExpiresAt(Instant value) { this.expiresAt = value; }
    /**
     * Возвращает время ответа.
     *
     * @return время ответа
     */
    public Instant getRespondedAt() { return respondedAt; }
    /**
     * Устанавливает значение поля.
     * @param value время ответа
     */
    public void setRespondedAt(Instant value) { this.respondedAt = value; }
}
