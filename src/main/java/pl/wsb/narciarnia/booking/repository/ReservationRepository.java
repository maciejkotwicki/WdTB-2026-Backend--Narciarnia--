package pl.wsb.narciarnia.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.wsb.narciarnia.booking.entity.Reservation;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;

import java.util.List;
import java.time.LocalDate;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomer_UserAccount_DisplayName(String displayName);

    @EntityGraph(attributePaths = {"customer", "customer.userAccount", "items", "items.equipment"})
    List<Reservation> findDetailedByCustomerIdOrderByCreatedAtDesc(Long customerId);

    @Query("""
            select distinct r
            from Reservation r
            join fetch r.customer c
            join fetch c.userAccount
            left join fetch r.items item
            left join fetch item.equipment
            where r.id = :id
            """)
    java.util.Optional<Reservation> findWithDetailsById(@Param("id") Long id);

    List<Reservation> findAllByStatusAndEndDateBefore(ReservationStatus status, LocalDate endDate);

    @Query("""
            select new pl.wsb.narciarnia.booking.repository.ReservationStatusCount(r.status, count(r))
            from Reservation r
            group by r.status
            order by r.status
            """)
    List<ReservationStatusCount> countReservationsByStatus();

    @Query("""
            select case when count(item) > 0 then true else false end
            from ReservationItem item
            join item.reservation r
            where item.equipment.id = :equipmentId
              and r.status <> :cancelled
              and r.startDate <= :requestedEnd
              and r.endDate >= :requestedStart
            """)
    boolean isEquipmentReserved(
            @Param("equipmentId") Long equipmentId,
            @Param("requestedStart") LocalDate requestedStart,
            @Param("requestedEnd") LocalDate requestedEnd,
            @Param("cancelled") ReservationStatus cancelled);
}
