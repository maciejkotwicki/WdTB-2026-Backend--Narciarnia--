package pl.wsb.narciarnia.equipment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import pl.wsb.narciarnia.equipment.entity.Equipment;
import pl.wsb.narciarnia.booking.entity.ReservationStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Collection;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findAllByActiveTrueOrderByNameAsc();

    @Query("""
            select e
            from Equipment e
            join fetch e.category
            where e.active = true
              and not exists (
                  select item.id
                  from ReservationItem item
                  join item.reservation r
                  where item.equipment = e
                    and r.status <> :cancelled
                    and r.startDate <= :endDate
                    and r.endDate >= :startDate
              )
            order by e.name
            """)
    List<Equipment> findAvailableBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("cancelled") ReservationStatus cancelled);

    Optional<Equipment> findByIdAndActiveTrue(Long id);

    Optional<Equipment> findBySerialNumber(String serialNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Equipment e where e.id in :ids order by e.id")
    List<Equipment> lockAllByIds(@Param("ids") Collection<Long> ids);

    @Query("""
            select distinct e
            from ReservationItem item
            join item.equipment e
            join item.reservation r
            where r.id = :reservationId
            order by e.name
            """)
    List<Equipment> findEquipmentInReservation(@Param("reservationId") Long reservationId);
}
