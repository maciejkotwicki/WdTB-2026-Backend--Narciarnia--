package pl.wsb.narciarnia.booking.api;

import pl.wsb.narciarnia.booking.entity.ReservationItem;

import java.math.BigDecimal;

public record ReservedEquipmentView(Long equipmentId, String name, BigDecimal dailyPrice) {

    public static ReservedEquipmentView from(ReservationItem item) {
        return new ReservedEquipmentView(
                item.getEquipment().getId(),
                item.getEquipment().getName(),
                item.getDailyPrice());
    }
}
