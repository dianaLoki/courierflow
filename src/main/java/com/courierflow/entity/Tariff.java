package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Настраиваемый тариф доставки. */
@Entity
@Table(name="tariffs")
public class Tariff {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Название тарифа. */
    @Column(nullable=false, length=100)
    private String name;
    /** Базовая стоимость. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal basePrice;
    /** Доплата за килограмм. */
    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal pricePerKg;
    /** Коэффициент срочности. */
    @Column(nullable=false, precision=8, scale=2)
    private BigDecimal urgencyCoefficient;
    /** Признак экспресс-тарифа. */
    @Column(nullable=false)
    private boolean express;
    /** Признак доступности. */
    @Column(nullable=false)
    private boolean active;
    /** Создает пустую сущность для JPA. */
    public Tariff() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает название тарифа.
     *
     * @return название тарифа
     */
    public String getName() { return name; }
    /**
     * Устанавливает значение поля.
     * @param value название тарифа
     */
    public void setName(String value) { this.name = value; }
    /**
     * Возвращает базовая стоимость.
     *
     * @return базовая стоимость
     */
    public BigDecimal getBasePrice() { return basePrice; }
    /**
     * Устанавливает значение поля.
     * @param value базовая стоимость
     */
    public void setBasePrice(BigDecimal value) { this.basePrice = value; }
    /**
     * Возвращает доплата за килограмм.
     *
     * @return доплата за килограмм
     */
    public BigDecimal getPricePerKg() { return pricePerKg; }
    /**
     * Устанавливает значение поля.
     * @param value доплата за килограмм
     */
    public void setPricePerKg(BigDecimal value) { this.pricePerKg = value; }
    /**
     * Возвращает коэффициент срочности.
     *
     * @return коэффициент срочности
     */
    public BigDecimal getUrgencyCoefficient() { return urgencyCoefficient; }
    /**
     * Устанавливает значение поля.
     * @param value коэффициент срочности
     */
    public void setUrgencyCoefficient(BigDecimal value) { this.urgencyCoefficient = value; }
    /**
     * Возвращает признак экспресс-тарифа.
     *
     * @return признак экспресс-тарифа
     */
    public boolean isExpress() { return express; }
    /**
     * Устанавливает значение поля.
     * @param value признак экспресс-тарифа
     */
    public void setExpress(boolean value) { this.express = value; }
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
