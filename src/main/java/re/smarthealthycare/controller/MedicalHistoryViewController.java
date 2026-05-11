package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.entity.MedicalRecord;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.MedicalHistoryService;
import re.smarthealthycare.service.SessionUserService;

@Controller
@RequestMapping("/patient/medical-history")
@RequiredArgsConstructor
public class MedicalHistoryViewController {

    private final MedicalHistoryService medicalHistoryService;
    private final SessionUserService sessionUserService;

    @GetMapping
    public String historyPage(HttpSession session, Model model) {
        User patient = sessionUserService.getCurrentUser(session);

        model.addAttribute("records", medicalHistoryService.getHistoryByPatient(patient));

        return "patient/medical-history/list";
    }

    @GetMapping("/{recordId}")
    public String detailPage(
            @PathVariable Long recordId,
            HttpSession session,
            Model model
    ) {
        User patient = sessionUserService.getCurrentUser(session);

        MedicalRecord record = medicalHistoryService.getRecordDetail(recordId, patient);
        Prescription prescription = medicalHistoryService.getPrescriptionByRecord(record);

        model.addAttribute("record", record);
        model.addAttribute("prescription", prescription);
        model.addAttribute("prescriptionDetails", medicalHistoryService.getPrescriptionDetails(prescription));

        return "patient/medical-history/detail";
    }
}