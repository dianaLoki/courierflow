package com.courierflow.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
/** Транзакционная блокировка PostgreSQL для последовательного изменения заказов и занятости курьеров. */
@Component
public class WorkflowLock {
    /** JDBC-интерфейс источника данных. */
    private final JdbcTemplate jdbc;
    /**
     * Создает компонент транзакционной блокировки.
     *
     * @param jdbc JDBC-интерфейс текущего источника данных
     */
    public WorkflowLock(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    /** Захватывает блокировку до завершения текущей транзакции. Вызывать только в транзакции. */
    public void acquire() { jdbc.execute("SELECT pg_advisory_xact_lock(7812401)"); }
}
