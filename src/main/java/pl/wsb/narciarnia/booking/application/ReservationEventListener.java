package pl.wsb.narciarnia.booking.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReservationEventListener {

    private static final Logger log = LoggerFactory.getLogger(ReservationEventListener.class);

    @TransactionalEventListener
    public void onReservationCreated(ReservationCreatedEvent event) {
        log.info("Created reservation {} for customer {}", event.reservationId(), event.customerId());
    }

    @TransactionalEventListener
    public void onReservationStatusChanged(ReservationStatusChangedEvent event) {
        log.info("Reservation {} changed from {} to {}",
                event.reservationId(), event.previousStatus(), event.newStatus());
    }
}
