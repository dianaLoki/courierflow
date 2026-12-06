package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Рабочий профиль курьера. */
@Entity
@Table(name="courier_profiles")
public class CourierProfile {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Идентификатор учетной записи. */
    @Column(nullable=false, unique=true)
    private Long userId;
    /** Рабочее состояние. */
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=24)
    private CourierStatus status;
    /** Начало смены. */
    private Instant shiftStartedAt;
    /** Последняя широта. */
    private Double latitude;
    /** Последняя долгота. */
    private Double longitude;
    /** Время получения координат. */
    private Instant locationUpdatedAt;
    /** Время последнего предложения. */
    private Instant lastAssignmentAt;
    /** Создает пустую сущность для JPA. */
    public CourierProfile() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает идентификатор учетной записи.
     *
     * @return идентификатор учетной записи
     */
    public Long getUserId() { return userId; }
    /**
     * Устанавливает значение поля.
     * @param value идентификатор учетной записи
     */
    public void setUserId(Long value) { this.userId = value; }
    /**
     * Возвращает рабочее состояние.
     *
     * @return рабочее состояние
     */
    public CourierStatus getStatus() { return status; }
    /**
     * Устанавливает значение поля.
     * @param value рабочее состояние
     */
    public void setStatus(CourierStatus value) { this.status = value; }
    /**
     * Возвращает начало смены.
     *
     * @return начало смены
     */
    public Instant getShiftStartedAt() { return shiftStartedAt; }
    /**
     * Устанавливает значение поля.
     * @param value начало смены
     */
    public void setShiftStartedAt(Instant value) { this.shiftStartedAt = value; }
    /**
     * Возвращает последняя широта.
     *
     * @return последняя широта
     */
    public Double getLatitude() { return latitude; }
    /**
     * Устанавливает значение поля.
     * @param value последняя широта
     */
    public void setLatitude(Double value) { this.latitude = value; }
    /**
     * Возвращает последняя долгота.
     *
     * @return последняя долгота
     */
    public Double getLongitude() { return longitude; }
    /**
     * Устанавливает значение поля.
     * @param value последняя долгота
     */
    public void setLongitude(Double value) { this.longitude = value; }
    /**
     * Возвращает время получения координат.
     *
     * @return время получения координат
     */
    public Instant getLocationUpdatedAt() { return locationUpdatedAt; }
    /**
     * Устанавливает значение поля.
     * @param value время получения координат
     */
    public void setLocationUpdatedAt(Instant value) { this.locationUpdatedAt = value; }
    /**
     * Возвращает время последнего предложения.
     *
     * @return время последнего предложения
     */
    public Instant getLastAssignmentAt() { return lastAssignmentAt; }
    /**
     * Устанавливает значение поля.
     * @param value время последнего предложения
     */
    public void setLastAssignmentAt(Instant value) { this.lastAssignmentAt = value; }
}
