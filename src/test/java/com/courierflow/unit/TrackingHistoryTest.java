package com.courierflow.unit;

import com.courierflow.domain.OrderStatus;
import com.courierflow.domain.TrackingHistory;
import com.courierflow.dto.ApiModels.HistoryView;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.courierflow.domain.OrderStatus.*;

/** Регрессионные проверки пользовательской истории статусов. */
class TrackingHistoryTest {
    /** Несколько циклов поиска представляются одним этапом с первоначальной датой. */
    @Test void repeatedOffersAreHidden() {
        var t=Instant.EPOCH;
        var values=List.of(new HistoryView(SEARCHING_COURIER,t),new HistoryView(AWAITING_ACCEPTANCE,t.plusSeconds(1)),
            new HistoryView(SEARCHING_COURIER,t.plusSeconds(120)),new HistoryView(AWAITING_ACCEPTANCE,t.plusSeconds(400)),
            new HistoryView(COURIER_ASSIGNED,t.plusSeconds(410)),new HistoryView(PICKING_UP,t.plusSeconds(415)));
        var result=TrackingHistory.simplify(values);
        assertEquals(List.of(SEARCHING_COURIER,COURIER_ASSIGNED,PICKING_UP),result.stream().map(HistoryView::status).toList());
        assertEquals(t,result.getFirst().changedAt());
        assertEquals(SEARCHING_COURIER,TrackingHistory.publicStatus(AWAITING_ACCEPTANCE));
    }
    /** Отложенный после редактирования заказ и конечный статус остаются в истории. */
    @Test void realTransitionsRemain() {
        var t=Instant.EPOCH;
        var values=List.of(SEARCHING_COURIER,SCHEDULED,SEARCHING_COURIER,CANCELLED).stream().map(s->new HistoryView(s,t)).toList();
        assertEquals(values,TrackingHistory.simplify(values));
        assertTrue(TrackingHistory.simplify(List.of()).isEmpty());
    }
}
