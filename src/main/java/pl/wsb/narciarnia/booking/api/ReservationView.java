package pl.wsb.narciarnia.booking.api;

import pl.wsb.narciarnia.booking.entity.Reservation;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservationView(
        Long id,
        Long customerId,
        String customerName,
        LocalDate startDate,
        LocalDate endDate,
        ReservationStatus status,
        String notes,
        List<ReservedEquipmentView> equipment,
        BigDecimal dailyTotal) {

    public static ReservationView from(Reservation reservation) {
        List<ReservedEquipmentView> equipment = reservation.getItems().stream()
                .map(ReservedEquipmentView::from)
                .toList();
        BigDecimal dailyTotal = equipment.stream()
                .map(ReservedEquipmentView::dailyPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReservationView(
                reservation.getId(),
                reservation.getCustomer().getId(),
                reservation.getCustomer().getFullName(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getStatus(),
                reservation.getNotes(),
                equipment,
                dailyTotal);
    }
}
