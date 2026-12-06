package com.courierflow.domain;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Set;
/** Чистые бизнес-правила, не зависящие от Spring и базы данных. */
public final class BusinessRules {
    /** Запрещает создание экземпляра утилитарного класса. */
    private BusinessRules() {}
    /**
     * Рассчитывает стоимость с учетом объемного веса.
     * @param weight вес в килограммах
     * @param length длина в сантиметрах
     * @param width ширина
     * @param height высота
     * @param base базовая цена
     * @param perKg цена за кг
     * @param surcharge доплата зоны
     * @param coefficient срочность
     * @return стоимость с точностью до копеек
     */
    public static BigDecimal price(BigDecimal weight, BigDecimal length, BigDecimal width, BigDecimal height,
            BigDecimal base, BigDecimal perKg, BigDecimal surcharge, BigDecimal coefficient) {
        BigDecimal volume = length.multiply(width).multiply(height).divide(BigDecimal.valueOf(5000));
        return base.add(weight.max(volume).multiply(perKg)).add(surcharge).multiply(coefficient).setScale(2,RoundingMode.HALF_UP);
    }
    /**
     * Проверяет, является ли состояние конечным.
     * @param status состояние
     * @return является ли оно конечным
     */
    public static boolean terminal(OrderStatus status) { return Set.of(OrderStatus.DELIVERED,OrderStatus.CANCELLED,OrderStatus.FAILED).contains(status); }
    /**
     * Проверяет возможность редактирования.
     * @param status состояние
     * @return можно ли редактировать заказ
     */
    public static boolean editable(OrderStatus status) { return Set.of(OrderStatus.SCHEDULED,OrderStatus.SEARCHING_COURIER,OrderStatus.AWAITING_ACCEPTANCE).contains(status); }
    /**
     * Проверяет возможность отмены клиентом.
     * @param status состояние
     * @return возможна ли отмена клиентом
     */
    public static boolean cancellable(OrderStatus status) { return editable(status) || status==OrderStatus.COURIER_ASSIGNED || status==OrderStatus.PICKING_UP; }
    /**
     * Проверяет допустимость перехода состояния курьером.
     * @param from текущее состояние
     * @param to новое состояние
     * @return допустимость действия курьера
     */
    public static boolean courierTransition(OrderStatus from, OrderStatus to) {
        return switch(from) {
            case COURIER_ASSIGNED -> to==OrderStatus.PICKING_UP;
            case PICKING_UP -> to==OrderStatus.PICKED_UP || to==OrderStatus.FAILED;
            case PICKED_UP -> to==OrderStatus.IN_TRANSIT || to==OrderStatus.FAILED;
            case IN_TRANSIT -> to==OrderStatus.DELIVERED || to==OrderStatus.FAILED;
            default -> false;
        };
    }
    /**
     * Определяет момент начала поиска курьера.
     * @param requested желаемое время
     * @param now текущее время
     * @return пора ли искать курьера
     */
    public static boolean due(Instant requested, Instant now) { return requested==null || !requested.isAfter(now.plusSeconds(3600)); }
    /**
     * Вычисляет расстояние по прямой по формуле гаверсинусов.
     * @param a широта первой точки
     * @param b долгота первой точки
     * @param c широта второй точки
     * @param d долгота второй точки
     * @return расстояние в километрах
     */
    public static double distance(double a,double b,double c,double d) {
        double p=Math.toRadians(c-a), q=Math.toRadians(d-b);
        double x=Math.pow(Math.sin(p/2),2)+Math.cos(Math.toRadians(a))*Math.cos(Math.toRadians(c))*Math.pow(Math.sin(q/2),2);
        return 6371*2*Math.asin(Math.sqrt(Math.min(1,x)));
    }
}
