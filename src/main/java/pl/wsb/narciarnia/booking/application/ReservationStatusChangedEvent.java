package pl.wsb.narciarnia.booking.application;

import pl.wsb.narciarnia.booking.entity.ReservationStatus;

public record ReservationStatusChangedEvent(
        Long reservationId,
        ReservationStatus previousStatus,
        ReservationStatus newStatus) {
}
