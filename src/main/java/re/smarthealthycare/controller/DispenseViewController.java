package re.smarthealthycare.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.service.DispenseService;

@Controller
@RequestMapping("/admin/dispense")
@RequiredArgsConstructor
public class DispenseViewController {

    private final DispenseService dispenseService;

    @GetMapping
    public String waitingPrescriptions(Model model) {
        model.addAttribute("prescriptions", dispenseService.getWaitingPrescriptions());
        return "admin/dispense/list";
    }

    @GetMapping("/all")
    public String allPrescriptions(Model model) {
        model.addAttribute("prescriptions", dispenseService.getAllPrescriptions());
        return "admin/dispense/list";
    }

    @GetMapping("/{prescriptionId}")
    public String detailPage(
            @PathVariable Long prescriptionId,
            Model model
    ) {
        Prescription prescription = dispenseService.getPrescriptionById(prescriptionId);

        model.addAttribute("prescription", prescription);
        model.addAttribute("details", dispenseService.getPrescriptionDetails(prescription));

        return "admin/dispense/detail";
    }

    @PostMapping("/{prescriptionId}/confirm")
    public String confirmDispense(
            @PathVariable Long prescriptionId,
            Model model
    ) {
        try {
            dispenseService.confirmDispense(prescriptionId);
            return "redirect:/admin/dispense?dispensed=true";
        } catch (Exception e) {
            Prescription prescription = dispenseService.getPrescriptionById(prescriptionId);

            model.addAttribute("error", e.getMessage());
            model.addAttribute("prescription", prescription);
            model.addAttribute("details", dispenseService.getPrescriptionDetails(prescription));

            return "admin/dispense/detail";
        }
    }
}