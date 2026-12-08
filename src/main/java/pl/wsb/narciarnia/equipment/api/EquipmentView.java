package pl.wsb.narciarnia.equipment.api;

import pl.wsb.narciarnia.equipment.entity.Equipment;
import pl.wsb.narciarnia.equipment.entity.EquipmentCondition;

import java.math.BigDecimal;

public record EquipmentView(
        Long id,
        String name,
        String brand,
        String serialNumber,
        String size,
        BigDecimal dailyPrice,
        EquipmentCondition condition,
        String category,
        Integer minHeightCm,
        Integer maxHeightCm,
        String recommendedLevel) {

    public static EquipmentView from(Equipment equipment) {
        return new EquipmentView(
                equipment.getId(),
                equipment.getName(),
                equipment.getBrand(),
                equipment.getSerialNumber(),
                equipment.getSizeLabel(),
                equipment.getDailyPrice(),
                equipment.getCondition(),
                equipment.getCategory().getName(),
                equipment.getSpecification().getMinHeightCm(),
                equipment.getSpecification().getMaxHeightCm(),
                equipment.getSpecification().getRecommendedLevel());
    }
}
