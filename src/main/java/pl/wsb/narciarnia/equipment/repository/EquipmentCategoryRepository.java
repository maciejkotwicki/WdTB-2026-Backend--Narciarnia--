package pl.wsb.narciarnia.equipment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wsb.narciarnia.equipment.entity.EquipmentCategory;

import java.util.List;

public interface EquipmentCategoryRepository extends JpaRepository<EquipmentCategory, Long> {

    List<EquipmentCategory> findAllByActiveTrueOrderBySortOrderAsc();
}
