package pl.wsb.narciarnia.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wsb.narciarnia.booking.entity.ReservationItem;

import java.util.List;

public interface ReservationItemRepository extends JpaRepository<ReservationItem, Long> {

    List<ReservationItem> findAllByReservationId(Long reservationId);
}
