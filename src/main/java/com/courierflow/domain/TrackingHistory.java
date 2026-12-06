package com.courierflow.domain;

import com.courierflow.dto.ApiModels.HistoryView;
import java.util.ArrayList;
import java.util.List;

/** Преобразует технические переходы в понятную хронологию доставки. */
public final class TrackingHistory {
    /** Не допускает создание экземпляра утилитарного класса. */
    private TrackingHistory() {}

    /**
     * Скрывает промежуточное состояние ожидания ответа курьера.
     * @param status внутренний статус
     * @return статус, видимый клиенту
     */
    public static OrderStatus publicStatus(OrderStatus status) {
        return status == OrderStatus.AWAITING_ACCEPTANCE ? OrderStatus.SEARCHING_COURIER : status;
    }

    /**
     * Объединяет последовательные одинаковые этапы, сохраняя первое время каждого этапа.
     * Возврат к планированию после редактирования заказа остается самостоятельным событием.
     * @param history упорядоченная история переходов
     * @return пользовательская история без технических повторов
     */
    public static List<HistoryView> simplify(List<HistoryView> history) {
        List<HistoryView> result = new ArrayList<>();
        OrderStatus previous = null;
        for (var entry : history) {
            OrderStatus current = publicStatus(entry.status());
            if (current != previous) result.add(new HistoryView(current, entry.changedAt()));
            previous = current;
        }
        return List.copyOf(result);
    }
}
