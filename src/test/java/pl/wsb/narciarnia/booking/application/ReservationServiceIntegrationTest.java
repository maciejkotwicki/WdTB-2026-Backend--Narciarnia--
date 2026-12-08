package pl.wsb.narciarnia.booking.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.narciarnia.booking.api.CreateReservationRequest;
import pl.wsb.narciarnia.booking.entity.Reservation;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;
import pl.wsb.narciarnia.booking.repository.ReservationRepository;
import pl.wsb.narciarnia.customer.repository.CustomerRepository;
import pl.wsb.narciarnia.equipment.repository.EquipmentRepository;
import pl.wsb.narciarnia.shared.BusinessRuleException;
import pl.wsb.narciarnia.shared.InvalidRequestException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ReservationServiceIntegrationTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ReservationMaintenanceService maintenanceService;

    @Autowired
    private ReservationPolicyProperties policy;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void createsAndCancelsReservation() {
        var customer = customerRepository.findByUserAccountEmail("s855508@student.wroclaw.merito.pl").orElseThrow();
        var equipment = equipmentRepository.findBySerialNumber("NAR-SKI-001").orElseThrow();
        var dates = nextAvailableDates();

        var created = reservationService.create(new CreateReservationRequest(
                customer.getId(), dates.getFirst(), dates.getLast(), List.of(equipment.getId()), null));

        assertThat(created.status()).isEqualTo(ReservationStatus.PENDING);
        assertThat(created.equipment()).hasSize(1);

        var cancelled = reservationService.cancel(created.id());
        assertThat(cancelled.status()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    void doesNotAllowOverlappingEquipmentReservations() {
        var customer = customerRepository.findByUserAccountEmail("s855508@student.wroclaw.merito.pl").orElseThrow();
        var equipment = equipmentRepository.findBySerialNumber("NAR-SKI-001").orElseThrow();
        var dates = nextAvailableDates();
        var request = new CreateReservationRequest(
                customer.getId(), dates.getFirst(), dates.getLast(), List.of(equipment.getId()), null);

        reservationService.create(request);

        assertThatThrownBy(() -> reservationService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("jest już zarezerwowany");
    }

    @Test
    void rejectsEndDateThatIsNotAfterStartDate() {
        var customer = customerRepository.findByUserAccountEmail("s855508@student.wroclaw.merito.pl").orElseThrow();
        var equipment = equipmentRepository.findBySerialNumber("NAR-SKI-001").orElseThrow();
        LocalDate start = LocalDate.now().plusDays(5);

        assertThatThrownBy(() -> reservationService.create(new CreateReservationRequest(
                customer.getId(), start, start, List.of(equipment.getId()), null)))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("późniejsza");
    }

    @Test
    void completesExpiredConfirmedReservationsWhenEnabled() {
        var customer = customerRepository.findByUserAccountEmail("s855508@student.wroclaw.merito.pl").orElseThrow();
        Reservation expired = new Reservation(
                customer, LocalDate.now().minusDays(3), LocalDate.now().minusDays(1), "Expired reservation test");
        expired.confirm();
        Long reservationId = reservationRepository.saveAndFlush(expired).getId();
        policy.setAutoCompleteExpiredReservations(true);

        try {
            assertThat(maintenanceService.completeExpiredReservations()).isPositive();
            assertThat(reservationRepository.findById(reservationId).orElseThrow().getStatus())
                    .isEqualTo(ReservationStatus.COMPLETED);
        } finally {
            policy.setAutoCompleteExpiredReservations(false);
        }
    }

    private static List<LocalDate> nextAvailableDates() {
        LocalDate start = LocalDate.now().plusDays(40);
        return List.of(start, start.plusDays(2));
    }
}
