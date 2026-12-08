package pl.wsb.narciarnia.equipment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import pl.wsb.narciarnia.booking.entity.ReservationItem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 60)
    private String brand;

    @Column(name = "serial_number", nullable = false, unique = true, length = 40)
    private String serialNumber;

    @Column(name = "size_label", nullable = false, length = 20)
    private String sizeLabel;

    @Column(name = "daily_price", nullable = false, precision = 8, scale = 2)
    private BigDecimal dailyPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EquipmentCondition condition;

    @Column(nullable = false)
    private boolean active;

    @Embedded
    private EquipmentSpecification specification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private EquipmentCategory category;

    @OneToMany(mappedBy = "equipment")
    private List<ReservationItem> reservationItems = new ArrayList<>();

    protected Equipment() {
    }

    public Equipment(String name, String brand, String serialNumber, String sizeLabel, BigDecimal dailyPrice,
                     EquipmentCondition condition, boolean active, EquipmentSpecification specification,
                     EquipmentCategory category) {
        this.name = name;
        this.brand = brand;
        this.serialNumber = serialNumber;
        this.sizeLabel = sizeLabel;
        this.dailyPrice = dailyPrice;
        this.condition = condition;
        this.active = active;
        this.specification = specification;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public BigDecimal getDailyPrice() {
        return dailyPrice;
    }

    public EquipmentCondition getCondition() {
        return condition;
    }

    public boolean isActive() {
        return active;
    }

    public EquipmentSpecification getSpecification() {
        return specification;
    }

    public EquipmentCategory getCategory() {
        return category;
    }
}
