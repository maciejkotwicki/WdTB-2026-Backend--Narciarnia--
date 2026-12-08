package pl.wsb.narciarnia.equipment.api;

import pl.wsb.narciarnia.equipment.entity.EquipmentCategory;

public record EquipmentCategoryView(Long id, String name, String description) {

    public static EquipmentCategoryView from(EquipmentCategory category) {
        return new EquipmentCategoryView(category.getId(), category.getName(), category.getDescription());
    }
}
