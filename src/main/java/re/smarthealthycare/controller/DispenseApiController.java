package re.smarthealthycare.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.model.entity.PrescriptionDetail;
import re.smarthealthycare.service.DispenseService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dispense")
@RequiredArgsConstructor
public class DispenseApiController {

    private final DispenseService dispenseService;

    @GetMapping
    public List<Prescription> waitingPrescriptions() {
        return dispenseService.getWaitingPrescriptions();
    }

    @GetMapping("/{prescriptionId}/details")
    public List<PrescriptionDetail> details(@PathVariable Long prescriptionId) {
        Prescription prescription = dispenseService.getPrescriptionById(prescriptionId);
        return dispenseService.getPrescriptionDetails(prescription);
    }

    @PostMapping("/{prescriptionId}/confirm")
    public Map<String, Object> confirm(@PathVariable Long prescriptionId) {
        dispenseService.confirmDispense(prescriptionId);

        return Map.of(
                "message", "Xác nhận phát thuốc thành công",
                "prescriptionId", prescriptionId
        );
    }
}