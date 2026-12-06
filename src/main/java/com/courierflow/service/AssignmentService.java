package com.courierflow.service;
import com.courierflow.domain.*;
import com.courierflow.entity.*;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;
/** Ранжирование доступных курьеров: расстояние, нагрузка, время ожидания и идентификатор. */
@Service
public class AssignmentService {
    /** Создает экземпляр компонента для использования Spring. */
    public AssignmentService() {}
    /**
     * Сравнивает кандидатов. При отсутствии свежих координат хотя бы у одного кандидата применяется общий режим по нагрузке.
     * @param order заказ
     * @param candidates свободные курьеры
     * @param deliveries заказы для подсчета нагрузки
     * @param now время подбора
     * @return лучший кандидат либо пустое значение
     */
    public Optional<CourierProfile> choose(DeliveryOrder order,List<CourierProfile> candidates,List<DeliveryOrder> deliveries,Instant now){
        var eligible=candidates.stream().filter(c->c.getStatus()==CourierStatus.AVAILABLE).toList();
        boolean geo=order.getPickupLatitude()!=null && order.getPickupLongitude()!=null && eligible.stream().allMatch(c->c.getLatitude()!=null && c.getLongitude()!=null && c.getLocationUpdatedAt()!=null && !c.getLocationUpdatedAt().isBefore(now.minusSeconds(600)));
        Comparator<CourierProfile> comparator=Comparator.comparingLong(c->load(c,deliveries));
        if(geo) comparator=Comparator.<CourierProfile>comparingDouble(c->BusinessRules.distance(c.getLatitude(),c.getLongitude(),order.getPickupLatitude(),order.getPickupLongitude())).thenComparing(comparator);
        return eligible.stream().min(comparator.thenComparing(CourierProfile::getLastAssignmentAt,Comparator.nullsFirst(Comparator.naturalOrder())).thenComparing(CourierProfile::getId));
    }
    /**
     * Подсчитывает выполненные курьером доставки за смену.
     *
     * @param c курьер
     * @param deliveries заказы
     * @return количество доставленных заказов за текущую смену
     */
    private long load(CourierProfile c,List<DeliveryOrder> deliveries){return deliveries.stream().filter(o->Objects.equals(o.getCourierId(),c.getId()) && o.getStatus()==OrderStatus.DELIVERED && o.getCompletedAt()!=null && c.getShiftStartedAt()!=null && !o.getCompletedAt().isBefore(c.getShiftStartedAt())).count();}
}
