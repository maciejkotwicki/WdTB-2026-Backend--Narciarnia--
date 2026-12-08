package pl.wsb.narciarnia.equipment.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.wsb.narciarnia.equipment.api.EquipmentCategoryView;
import pl.wsb.narciarnia.equipment.api.EquipmentView;
import pl.wsb.narciarnia.equipment.application.EquipmentService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping("/equipment")
    public List<EquipmentView> listEquipment() {
        return equipmentService.listAvailableEquipment();
    }

    @GetMapping("/equipment/{id}")
    public EquipmentView getEquipment(@PathVariable Long id) {
        return equipmentService.getEquipment(id);
    }

    @GetMapping("/equipment-categories")
    public List<EquipmentCategoryView> listCategories() {
        return equipmentService.listCategories();
    }
}
