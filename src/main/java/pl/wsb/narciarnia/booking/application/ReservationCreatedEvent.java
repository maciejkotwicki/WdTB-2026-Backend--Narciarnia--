package pl.wsb.narciarnia.booking.application;

public record ReservationCreatedEvent(Long reservationId, Long customerId) {
}
