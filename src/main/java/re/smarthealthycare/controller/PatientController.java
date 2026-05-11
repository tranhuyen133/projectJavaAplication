package re.smarthealthycare.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @GetMapping("/dashboard")
    public Map<String, Object> patientDashboard() {
        return Map.of(
                "message", "Đây là trang bệnh nhân",
                "permission", "Chỉ PATIENT được truy cập"
        );
    }
}