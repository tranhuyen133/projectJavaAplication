package re.smarthealthycare.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.MedicineRequest;
import re.smarthealthycare.model.entity.Medicine;
import re.smarthealthycare.service.MedicineService;

@Controller
@RequestMapping("/admin/medicines")
@RequiredArgsConstructor
public class MedicineViewController {

    private final MedicineService medicineService;

    @GetMapping
    public String listMedicines(Model model) {
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        return "admin/medicines/list";
    }

    @GetMapping("/create")
    public String createMedicinePage(Model model) {
        model.addAttribute("medicineRequest", new MedicineRequest());
        return "admin/medicines/form";
    }

    @PostMapping("/create")
    public String createMedicine(
            @Valid @ModelAttribute("medicineRequest") MedicineRequest medicineRequest,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/medicines/form";
        }

        try {
            medicineService.createMedicine(medicineRequest);
            return "redirect:/admin/medicines?created=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/medicines/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editMedicinePage(@PathVariable Long id, Model model) {
        Medicine medicine = medicineService.getMedicineById(id);

        MedicineRequest request = new MedicineRequest();
        request.setName(medicine.getName());
        request.setUnit(medicine.getUnit());
        request.setDescription(medicine.getDescription());
        request.setStockQuantity(medicine.getStockQuantity());
        request.setPrice(medicine.getPrice());

        model.addAttribute("medicineId", id);
        model.addAttribute("medicineRequest", request);

        return "admin/medicines/form";
    }

    @PostMapping("/edit/{id}")
    public String updateMedicine(
            @PathVariable Long id,
            @Valid @ModelAttribute("medicineRequest") MedicineRequest medicineRequest,
            BindingResult bindingResult,
            Model model
    ) {
        model.addAttribute("medicineId", id);

        if (bindingResult.hasErrors()) {
            return "admin/medicines/form";
        }

        try {
            medicineService.updateMedicine(id, medicineRequest);
            return "redirect:/admin/medicines?updated=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/medicines/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return "redirect:/admin/medicines?deleted=true";
    }
}