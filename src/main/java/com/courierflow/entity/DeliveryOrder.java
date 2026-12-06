package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Заявка на курьерскую доставку. */
@Entity
@Table(name="delivery_orders")
public class DeliveryOrder {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Идентификатор клиента. */
    @Column(nullable=false)
    private Long clientId;
    /** Идентификатор профиля назначенного курьера. */
    private Long courierId;
    /** Идентификатор тарифа. */
    @Column(nullable=false)
    private Long tariffId;
    /** Идентификатор зоны. */
    @Column(nullable=false)
    private Long zoneId;
    /** Случайный уникальный трек-номер. */
    @Column(nullable=false, unique=true, length=40)
    private String trackingNumber;
    /** Имя отправителя. */
    @Column(nullable=false, length=120)
    private String senderName;
    /** Телефон отправителя. */
    @Column(nullable=false, length=30)
    private String senderPhone;
    /** Адрес отправления. */
    @Column(nullable=false, length=300)
    private String senderAddress;
    /** Имя получателя. */
    @Column(nullable=false, length=120)
    private String recipientName;
    /** Телефон получателя. */
    @Column(nullable=false, length=30)
    private String recipientPhone;
    /** Адрес получения. */
    @Column(nullable=false, length=300)
    private String recipientAddress;
    /** Широта отправления. */
    private Double pickupLatitude;
    /** Долгота отправления. */
    private Double pickupLongitude;
    /** Широта получения. */
    private Double dropoffLatitude;
    /** Долгота получения. */
    private Double dropoffLongitude;
    /** Фактический вес. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal weight;
    /** Длина. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal length;
    /** Ширина. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal width;
    /** Высота. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal height;
    /** Зафиксированная цена. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal price;
    /** Комментарий к доставке. */
    @Column(length=1000)
    private String comment;
    /** Текущее состояние. */
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30)
    private OrderStatus status;
    /** Признак экспресс-доставки. */
    @Column(nullable=false)
    private boolean express;
    /** Желаемое время доставки. */
    private Instant requestedDeliveryAt;
    /** Время создания. */
    @Column(nullable=false)
    private Instant createdAt;
    /** Последнее изменение. */
    @Column(nullable=false)
    private Instant updatedAt;
    /** Время окончания. */
    private Instant completedAt;
    /** Создает пустую сущность для JPA. */
    public DeliveryOrder() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает идентификатор клиента.
     *
     * @return идентификатор клиента
     */
    public Long getClientId() { return clientId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор клиента
     */
    public void setClientId(Long value) { this.clientId = value; }
    /**
     * Возвращает идентификатор профиля назначенного курьера.
     *
     * @return идентификатор профиля назначенного курьера
     */
    public Long getCourierId() { return courierId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор профиля назначенного курьера
     */
    public void setCourierId(Long value) { this.courierId = value; }
    /**
     * Возвращает идентификатор тарифа.
     *
     * @return идентификатор тарифа
     */
    public Long getTariffId() { return tariffId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор тарифа
     */
    public void setTariffId(Long value) { this.tariffId = value; }
    /**
     * Возвращает идентификатор зоны.
     *
     * @return идентификатор зоны
     */
    public Long getZoneId() { return zoneId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор зоны
     */
    public void setZoneId(Long value) { this.zoneId = value; }
    /**
     * Возвращает случайный уникальный трек-номер.
     *
     * @return случайный уникальный трек-номер
     */
    public String getTrackingNumber() { return trackingNumber; }
    /**
     * Устанавливает значение поля.
     * @param value случайный уникальный трек-номер
     */
    public void setTrackingNumber(String value) { this.trackingNumber = value; }
    /**
     * Возвращает имя отправителя.
     *
     * @return имя отправителя
     */
    public String getSenderName() { return senderName; }
    /**
     * Устанавливает значение поля.
     * @param value имя отправителя
     */
    public void setSenderName(String value) { this.senderName = value; }
    /**
     * Возвращает телефон отправителя.
     *
     * @return телефон отправителя
     */
    public String getSenderPhone() { return senderPhone; }
    /**
     * Устанавливает значение поля.
     * @param value телефон отправителя
     */
    public void setSenderPhone(String value) { this.senderPhone = value; }
    /**
     * Возвращает адрес отправления.
     *
     * @return адрес отправления
     */
    public String getSenderAddress() { return senderAddress; }
    /**
     * Устанавливает значение поля.
     * @param value адрес отправления
     */
    public void setSenderAddress(String value) { this.senderAddress = value; }
    /**
     * Возвращает имя получателя.
     *
     * @return имя получателя
     */
    public String getRecipientName() { return recipientName; }
    /**
     * Устанавливает значение поля.
     * @param value имя получателя
     */
    public void setRecipientName(String value) { this.recipientName = value; }
    /**
     * Возвращает телефон получателя.
     *
     * @return телефон получателя
     */
    public String getRecipientPhone() { return recipientPhone; }
    /**
     * Устанавливает значение поля.
     * @param value телефон получателя
     */
    public void setRecipientPhone(String value) { this.recipientPhone = value; }
    /**
     * Возвращает адрес получения.
     *
     * @return адрес получения
     */
    public String getRecipientAddress() { return recipientAddress; }
    /**
     * Устанавливает значение поля.
     * @param value адрес получения
     */
    public void setRecipientAddress(String value) { this.recipientAddress = value; }
    /**
     * Возвращает широта отправления.
     *
     * @return широта отправления
     */
    public Double getPickupLatitude() { return pickupLatitude; }
    /**
     * Устанавливает значение поля.
     * @param value широта отправления
     */
    public void setPickupLatitude(Double value) { this.pickupLatitude = value; }
    /**
     * Возвращает долгота отправления.
     *
     * @return долгота отправления
     */
    public Double getPickupLongitude() { return pickupLongitude; }
    /**
     * Устанавливает значение поля.
     * @param value долгота отправления
     */
    public void setPickupLongitude(Double value) { this.pickupLongitude = value; }
    /**
     * Возвращает широта получения.
     *
     * @return широта получения
     */
    public Double getDropoffLatitude() { return dropoffLatitude; }
    /**
     * Устанавливает значение поля.
     * @param value широта получения
     */
    public void setDropoffLatitude(Double value) { this.dropoffLatitude = value; }
    /**
     * Возвращает долгота получения.
     *
     * @return долгота получения
     */
    public Double getDropoffLongitude() { return dropoffLongitude; }
    /**
     * Устанавливает значение поля.
     * @param value долгота получения
     */
    public void setDropoffLongitude(Double value) { this.dropoffLongitude = value; }
    /**
     * Возвращает фактический вес.
     *
     * @return фактический вес
     */
    public BigDecimal getWeight() { return weight; }
    /**
     * Устанавливает значение поля.
     * @param value фактический вес
     */
    public void setWeight(BigDecimal value) { this.weight = value; }
    /**
     * Возвращает длина.
     *
     * @return длина
     */
    public BigDecimal getLength() { return length; }
    /**
     * Устанавливает значение поля.
     * @param value длина
     */
    public void setLength(BigDecimal value) { this.length = value; }
    /**
     * Возвращает ширина.
     *
     * @return ширина
     */
    public BigDecimal getWidth() { return width; }
    /**
     * Устанавливает значение поля.
     * @param value ширина
     */
    public void setWidth(BigDecimal value) { this.width = value; }
    /**
     * Возвращает высота.
     *
     * @return высота
     */
    public BigDecimal getHeight() { return height; }
    /**
     * Устанавливает значение поля.
     * @param value высота
     */
    public void setHeight(BigDecimal value) { this.height = value; }
    /**
     * Возвращает зафиксированная цена.
     *
     * @return зафиксированная цена
     */
    public BigDecimal getPrice() { return price; }
    /**
     * Устанавливает значение поля.
     * @param value зафиксированная цена
     */
    public void setPrice(BigDecimal value) { this.price = value; }
    /**
     * Возвращает комментарий к доставке.
     *
     * @return комментарий к доставке
     */
    public String getComment() { return comment; }
    /**
     * Устанавливает значение поля.
     * @param value комментарий к доставке
     */
    public void setComment(String value) { this.comment = value; }
    /**
     * Возвращает текущее состояние.
     *
     * @return текущее состояние
     */
    public OrderStatus getStatus() { return status; }
    /**
     * Устанавливает значение поля.
     * @param value текущее состояние
     */
    public void setStatus(OrderStatus value) { this.status = value; }
    /**
     * Возвращает признак экспресс-доставки.
     *
     * @return признак экспресс-доставки
     */
    public boolean isExpress() { return express; }
    /**
     * Устанавливает значение поля.
     * @param value признак экспресс-доставки
     */
    public void setExpress(boolean value) { this.express = value; }
    /**
     * Возвращает желаемое время доставки.
     *
     * @return желаемое время доставки
     */
    public Instant getRequestedDeliveryAt() { return requestedDeliveryAt; }
    /**
     * Устанавливает значение поля.
     * @param value желаемое время доставки
     */
    public void setRequestedDeliveryAt(Instant value) { this.requestedDeliveryAt = value; }
    /**
     * Возвращает время создания.
     *
     * @return время создания
     */
    public Instant getCreatedAt() { return createdAt; }
    /**
     * Устанавливает значение поля.
     * @param value время создания
     */
    public void setCreatedAt(Instant value) { this.createdAt = value; }
    /**
     * Возвращает последнее изменение.
     *
     * @return последнее изменение
     */
    public Instant getUpdatedAt() { return updatedAt; }
    /**
     * Устанавливает значение поля.
     * @param value последнее изменение
     */
    public void setUpdatedAt(Instant value) { this.updatedAt = value; }
    /**
     * Возвращает время окончания.
     *
     * @return время окончания
     */
    public Instant getCompletedAt() { return completedAt; }
    /**
     * Устанавливает значение поля.
     * @param value время окончания
     */
    public void setCompletedAt(Instant value) { this.completedAt = value; }
}
