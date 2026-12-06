package com.courierflow.service;
import com.courierflow.domain.OrderStatus;
import com.courierflow.domain.BusinessRules;
import com.courierflow.entity.DeliveryOrder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
/** Агрегирование статистики по сохраненным заказам и экспорт CSV. */
@Service
public class StatisticsService {
    /** Доступ к заказам или сервис заказов. */
    private final OrderService orders;
    /**
     * Создает компонент с необходимыми зависимостями.
     *
     * @param orders сервис заказов
     */
    public StatisticsService(OrderService orders){this.orders=orders;}
    /**
     * Формирует сводные показатели доступных доставок.
     *
     * @param email имя сессии
     * @return агрегаты разрешенных заказов
     */
    public Map<String,Object> summary(String email){
        var list=orders.statisticsOrders(email);var completed=list.stream().filter(o->o.getStatus()==OrderStatus.DELIVERED).toList();
        var map=new LinkedHashMap<String,Object>();map.put("total",list.size());map.put("active",list.stream().filter(o->!BusinessRules.terminal(o.getStatus())).count());map.put("delivered",completed.size());
        map.put("revenue",completed.stream().map(DeliveryOrder::getPrice).reduce(BigDecimal.ZERO,BigDecimal::add));
        map.put("averageMinutes",Math.round(completed.stream().filter(o->o.getCompletedAt()!=null).mapToLong(o->Duration.between(o.getCreatedAt(),o.getCompletedAt()).toMinutes()).average().orElse(0)));
        Map<String,Long> byStatus=new LinkedHashMap<>();for(var s:OrderStatus.values())byStatus.put(s.name(),list.stream().filter(o->o.getStatus()==s).count());map.put("byStatus",byStatus);
        var byMonth=new TreeMap<String,Long>();for(var o:list)byMonth.merge(YearMonth.from(o.getCreatedAt().atZone(ZoneId.of("Europe/Moscow"))).toString(),1L,Long::sum);map.put("byMonth",byMonth);
        var byCourier=new TreeMap<Long,Long>();for(var o:completed)if(o.getCourierId()!=null)byCourier.merge(o.getCourierId(),1L,Long::sum);map.put("byCourier",byCourier);return map;
    }
    /**
     * Формирует отчет о доставках в формате CSV.
     *
     * @param email имя сессии администратора
     * @return CSV без персональных данных
     */
    public String csv(String email){StringBuilder b=new StringBuilder("﻿Трек-номер;Статус;Стоимость;Создан;Завершен\r\n");
        for(var o:orders.statisticsOrders(email))b.append(cell(o.getTrackingNumber())).append(';').append(o.getStatus()).append(';').append(o.getPrice().toPlainString()).append(';').append(o.getCreatedAt()).append(';').append(o.getCompletedAt()==null?"":o.getCompletedAt()).append("\r\n");return b.toString();}
    /**
     * Экранирует текст и предотвращает интерпретацию ячейки как формулы.
     * @param text исходный текст
     * @return поле CSV
     */
    public static String cell(String text){if(!text.isEmpty()&&"=+-@\t\r\n".indexOf(text.charAt(0))>=0)text="'"+text;return "\""+text.replace("\"","\"\"")+"\"";}
}
