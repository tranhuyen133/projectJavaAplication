package re.smarthealthycare.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public Map<String, Object> adminDashboard() {
        return Map.of(
                "message", "Đây là trang quản trị viên",
                "permission", "Chỉ ADMIN được truy cập"
        );
    }
}
