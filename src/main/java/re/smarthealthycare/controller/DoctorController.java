package re.smarthealthycare.controller;


import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @GetMapping("/dashboard")
    public Map<String, Object> doctorDashboard() {
        return Map.of(
                "message", "Đây là trang bác sĩ",
                "permission", "Chỉ DOCTOR được truy cập"
        );
    }
}