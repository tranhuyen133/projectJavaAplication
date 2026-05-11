package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.entity.MedicalRecord;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.model.entity.PrescriptionDetail;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.MedicalHistoryService;
import re.smarthealthycare.service.SessionUserService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patient/medical-history")
@RequiredArgsConstructor
public class MedicalHistoryApiController {

    private final MedicalHistoryService medicalHistoryService;
    private final SessionUserService sessionUserService;

    @GetMapping
    public List<MedicalRecord> history(HttpSession session) {
        User patient = sessionUserService.getCurrentUser(session);
        return medicalHistoryService.getHistoryByPatient(patient);
    }

    @GetMapping("/{recordId}")
    public Map<String, Object> detail(
            @PathVariable Long recordId,
            HttpSession session
    ) {
        User patient = sessionUserService.getCurrentUser(session);

        MedicalRecord record = medicalHistoryService.getRecordDetail(recordId, patient);
        Prescription prescription = medicalHistoryService.getPrescriptionByRecord(record);
        List<PrescriptionDetail> details = medicalHistoryService.getPrescriptionDetails(prescription);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("medicalRecord", record);
        result.put("prescription", prescription);
        result.put("prescriptionDetails", details);

        return result;
    }
}