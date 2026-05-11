package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.ExaminationRequest;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.ExaminationService;
import re.smarthealthycare.service.SessionUserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor/examinations")
@RequiredArgsConstructor
public class ExaminationApiController {

    private final ExaminationService examinationService;
    private final SessionUserService sessionUserService;

    @GetMapping
    public List<Appointment> pendingAppointments(HttpSession session) {
        User doctor = sessionUserService.getCurrentUser(session);
        return examinationService.getPendingAppointmentsForDoctor(doctor);
    }

    @PostMapping("/{appointmentId}")
    public Map<String, Object> completeExamination(
            @PathVariable Long appointmentId,
            HttpSession session,
            @Valid @RequestBody ExaminationRequest request
    ) {
        User doctor = sessionUserService.getCurrentUser(session);

        examinationService.completeExamination(appointmentId, doctor, request);

        return Map.of(
                "message", "Lưu kết quả khám thành công",
                "appointmentId", appointmentId
        );
    }
}