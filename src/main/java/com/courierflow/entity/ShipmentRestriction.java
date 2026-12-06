package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Справочная информация об ограничениях отправлений. */
@Entity
@Table(name="shipment_restrictions")
public class ShipmentRestriction {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Название ограничения. */
    @Column(nullable=false, length=100)
    private String name;
    /** Описание ограничения. */
    @Column(nullable=false, length=500)
    private String description;
    /** Признак доступности. */
    @Column(nullable=false)
    private boolean active;
    /** Создает пустую сущность для JPA. */
    public ShipmentRestriction() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает название ограничения.
     *
     * @return название ограничения
     */
    public String getName() { return name; }
    /**
     * Устанавливает значение поля.
     * @param value название ограничения
     */
    public void setName(String value) { this.name = value; }
    /**
     * Возвращает описание ограничения.
     *
     * @return описание ограничения
     */
    public String getDescription() { return description; }
    /**
     * Устанавливает значение поля.
     * @param value описание ограничения
     */
    public void setDescription(String value) { this.description = value; }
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
