package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Зона доставки и ее доплата. */
@Entity
@Table(name="delivery_zones")
public class DeliveryZone {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Название зоны. */
    @Column(nullable=false, length=100)
    private String name;
    /** Описание зоны. */
    @Column(nullable=false, length=500)
    private String description;
    /** Доплата. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal surcharge;
    /** Признак доступности. */
    @Column(nullable=false)
    private boolean active;
    /** Создает пустую сущность для JPA. */
    public DeliveryZone() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает название зоны.
     *
     * @return название зоны
     */
    public String getName() { return name; }
    /**
     * Устанавливает значение поля.
     * @param value название зоны
     */
    public void setName(String value) { this.name = value; }
    /**
     * Возвращает описание зоны.
     *
     * @return описание зоны
     */
    public String getDescription() { return description; }
    /**
     * Устанавливает значение поля.
     * @param value описание зоны
     */
    public void setDescription(String value) { this.description = value; }
    /**
     * Возвращает доплата.
     *
     * @return доплата
     */
    public BigDecimal getSurcharge() { return surcharge; }
    /**
     * Устанавливает значение поля.
     * @param value доплата
     */
    public void setSurcharge(BigDecimal value) { this.surcharge = value; }
    /**
     * Возвращает признак доступности.
     *
     * @return признак доступности
     */
    public boolean isActive() { return active; }
    /**
     * Устанавливает значение поля.
     * @param value признак доступности
     */
    public void setActive(boolean value) { this.active = value; }
}
