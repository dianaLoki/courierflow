package com.courierflow.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import com.courierflow.domain.*;
/** Учетная запись пользователя. */
@Entity
@Table(name="users")
public class UserAccount {
    /** Первичный ключ. */
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    /** Адрес электронной почты. */
    @Column(nullable=false, unique=true, length=160)
    private String email;
    /** Хеш пароля. */
    @Column(nullable=false, length=100)
    private String passwordHash;
    /** Имя пользователя. */
    @Column(nullable=false, length=120)
    private String fullName;
    /** Телефон. */
    @Column(nullable=false, length=30)
    private String phone;
    /** Роль. */
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private Role role;
    /** Признак доступности. */
    @Column(nullable=false)
    private boolean enabled;
    /** Создает пустую сущность для JPA. */
    public UserAccount() {}
    /**
     * Возвращает первичный ключ.
     *
     * @return первичный ключ
     */
    public Long getId() { return id; }
    /**
     * Возвращает адрес электронной почты.
     *
     * @return адрес электронной почты
     */
    public String getEmail() { return email; }
    /**
     * Устанавливает значение поля.
     * @param value адрес электронной почты
     */
    public void setEmail(String value) { this.email = value; }
    /**
     * Возвращает хеш пароля.
     *
     * @return хеш пароля
     */
    public String getPasswordHash() { return passwordHash; }
    /**
     * Устанавливает значение поля.
     * @param value хеш пароля
     */
    public void setPasswordHash(String value) { this.passwordHash = value; }
    /**
     * Возвращает имя пользователя.
     *
     * @return имя пользователя
     */
    public String getFullName() { return fullName; }
    /**
     * Устанавливает значение поля.
     * @param value имя пользователя
     */
    public void setFullName(String value) { this.fullName = value; }
    /**
     * Возвращает телефон.
     *
     * @return телефон
     */
    public String getPhone() { return phone; }
    /**
     * Устанавливает значение поля.
     * @param value телефон
     */
    public void setPhone(String value) { this.phone = value; }
    /**
     * Возвращает роль.
     *
     * @return роль
     */
    public Role getRole() { return role; }
    /**
     * Устанавливает значение поля.
     * @param value роль
     */
    public void setRole(Role value) { this.role = value; }
    /**
     * Возвращает признак доступности.
     *
     * @return признак доступности
     */
    public boolean isEnabled() { return enabled; }
    /**
     * Устанавливает значение поля.
     * @param value признак доступности
     */
    public void setEnabled(boolean value) { this.enabled = value; }
}
