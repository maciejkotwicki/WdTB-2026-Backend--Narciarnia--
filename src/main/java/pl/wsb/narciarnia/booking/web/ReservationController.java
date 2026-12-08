package pl.wsb.narciarnia.booking.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.wsb.narciarnia.booking.api.CreateReservationRequest;
import pl.wsb.narciarnia.booking.api.ReservationView;
import pl.wsb.narciarnia.booking.application.ReservationService;
import pl.wsb.narciarnia.booking.repository.ReservationStatusCount;
import pl.wsb.narciarnia.equipment.api.EquipmentView;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationView create(@Valid @RequestBody CreateReservationRequest request) {
        return reservationService.create(request);
    }

    @GetMapping("/{id}")
    public ReservationView get(@PathVariable Long id) {
        return reservationService.get(id);
    }

    @GetMapping("/customers/{customerId}")
    public List<ReservationView> listForCustomer(@PathVariable Long customerId) {
        return reservationService.listForCustomer(customerId);
    }

    @PostMapping("/{id}/confirm")
    public ReservationView confirm(@PathVariable Long id) {
        return reservationService.confirm(id);
    }

    @PostMapping("/{id}/cancel")
    public ReservationView cancel(@PathVariable Long id) {
        return reservationService.cancel(id);
    }

    @GetMapping("/statistics/status")
    public List<ReservationStatusCount> statusSummary() {
        return reservationService.statusSummary();
    }

    @GetMapping("/availability")
    public List<EquipmentView> availableEquipment(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return reservationService.availableEquipment(startDate, endDate);
    }
}
