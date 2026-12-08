package pl.wsb.narciarnia.booking.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;
import pl.wsb.narciarnia.equipment.entity.Equipment;
import pl.wsb.narciarnia.equipment.repository.EquipmentRepository;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql("/sql/lab04-investor-data.sql")
class InvestorQueriesTest {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    @DisplayName("P1 Rezerwacje klienta po nazwie konta użytkownika")
    void P1ReservationsForCustomerAccountName() {
        var reservations = reservationRepository.findByCustomer_UserAccount_DisplayName("Investor Test");

        assertThat(reservations).hasSize(1);
        assertThat(reservations.getFirst().getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    @DisplayName("P2 Sprzęt przypisany do wybranej rezerwacji")
    void P2EquipmentForReservation() {
        var reservation = reservationRepository.findByCustomer_UserAccount_DisplayName("Investor Test").getFirst();
        var equipment = equipmentRepository.findEquipmentInReservation(reservation.getId());

        assertThat(equipment).extracting(Equipment::getSerialNumber).containsExactly("LAB4-SKI");
    }

    @Test
    @DisplayName("P3 Liczba rezerwacji w podziale na status")
    void P3ReservationsGroupedByStatus() {
        var counts = reservationRepository.countReservationsByStatus();

        assertThat(counts).anySatisfy(count -> {
            assertThat(count.status()).isEqualTo(ReservationStatus.CONFIRMED);
            assertThat(count.total()).isPositive();
        });
    }
}
