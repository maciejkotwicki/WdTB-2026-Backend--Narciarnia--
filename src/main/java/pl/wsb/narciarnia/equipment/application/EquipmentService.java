package pl.wsb.narciarnia.equipment.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.narciarnia.equipment.api.EquipmentCategoryView;
import pl.wsb.narciarnia.equipment.api.EquipmentView;
import pl.wsb.narciarnia.equipment.repository.EquipmentCategoryRepository;
import pl.wsb.narciarnia.equipment.repository.EquipmentRepository;
import pl.wsb.narciarnia.shared.ResourceNotFoundException;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentCategoryRepository categoryRepository;

    public EquipmentService(EquipmentRepository equipmentRepository, EquipmentCategoryRepository categoryRepository) {
        this.equipmentRepository = equipmentRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<EquipmentView> listAvailableEquipment() {
        return equipmentRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(EquipmentView::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentView getEquipment(Long id) {
        return equipmentRepository.findByIdAndActiveTrue(id)
                .map(EquipmentView::from)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono aktywnego sprzętu o id " + id));
    }

    @Transactional(readOnly = true)
    public List<EquipmentCategoryView> listCategories() {
        return categoryRepository.findAllByActiveTrueOrderBySortOrderAsc().stream()
                .map(EquipmentCategoryView::from)
                .toList();
    }
}
