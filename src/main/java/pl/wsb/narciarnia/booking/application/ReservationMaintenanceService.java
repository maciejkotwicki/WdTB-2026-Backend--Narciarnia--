package pl.wsb.narciarnia.booking.application;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.narciarnia.booking.entity.Reservation;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;
import pl.wsb.narciarnia.booking.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationMaintenanceService {

    private final ReservationRepository reservationRepository;
    private final ReservationPolicyProperties policy;
    private final ApplicationEventPublisher eventPublisher;

    public ReservationMaintenanceService(
            ReservationRepository reservationRepository,
            ReservationPolicyProperties policy,
            ApplicationEventPublisher eventPublisher) {
        this.reservationRepository = reservationRepository;
        this.policy = policy;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public int completeExpiredReservations() {
        if (!policy.isAutoCompleteExpiredReservations()) {
            return 0;
        }

        List<Reservation> expired = reservationRepository.findAllByStatusAndEndDateBefore(
                ReservationStatus.CONFIRMED, LocalDate.now());
        expired.forEach(reservation -> {
            reservation.complete();
            eventPublisher.publishEvent(new ReservationStatusChangedEvent(
                    reservation.getId(), ReservationStatus.CONFIRMED, ReservationStatus.COMPLETED));
        });
        return expired.size();
    }
}
