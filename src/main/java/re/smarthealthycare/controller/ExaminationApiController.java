package re.smarthealthycare.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.ExaminationRequest;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.repository.UserRepository;
import re.smarthealthycare.service.ExaminationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor/examinations")
@RequiredArgsConstructor
public class ExaminationApiController {

    private final ExaminationService examinationService;
    private final UserRepository userRepository;

    @GetMapping
    public List<Appointment> pendingAppointments(Authentication authentication) {
        User doctor = getCurrentUser(authentication);
        return examinationService.getPendingAppointmentsForDoctor(doctor);
    }

    @PostMapping("/{appointmentId}")
    public Map<String, Object> completeExamination(
            @PathVariable Long appointmentId,
            Authentication authentication,
            @Valid @RequestBody ExaminationRequest request
    ) {
        User doctor = getCurrentUser(authentication);

        examinationService.completeExamination(appointmentId, doctor, request);

        return Map.of(
                "message", "Lưu kết quả khám thành công",
                "appointmentId", appointmentId
        );
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }
}

