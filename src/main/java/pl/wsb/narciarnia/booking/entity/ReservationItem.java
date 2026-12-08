package pl.wsb.narciarnia.booking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import pl.wsb.narciarnia.equipment.entity.Equipment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservation_item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"reservation_id", "equipment_id"}))
public class ReservationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(name = "daily_price", nullable = false, precision = 8, scale = 2)
    private BigDecimal dailyPrice;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ReservationItem() {
    }

    ReservationItem(Reservation reservation, Equipment equipment, BigDecimal dailyPrice) {
        this.reservation = reservation;
        this.equipment = equipment;
        this.dailyPrice = dailyPrice;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public BigDecimal getDailyPrice() {
        return dailyPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
