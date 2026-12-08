package pl.wsb.narciarnia.booking.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationLifecycleScheduler {

    private final ReservationMaintenanceService maintenanceService;

    public ReservationLifecycleScheduler(ReservationMaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @Scheduled(cron = "${narciarnia.reservation.completion-cron:0 0 * * * *}")
    public void completeExpiredReservations() {
        maintenanceService.completeExpiredReservations();
    }
}
