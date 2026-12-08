package pl.wsb.narciarnia.booking.repository;

import pl.wsb.narciarnia.booking.entity.ReservationStatus;

public record ReservationStatusCount(ReservationStatus status, Long total) {
}
