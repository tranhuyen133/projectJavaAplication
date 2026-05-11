package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home(HttpSession session) {
        String role = (String) session.getAttribute("currentUserRole");

        if (role == null) {
            return "home";
        }

        if (role.equals("ADMIN")) {
            return "redirect:/admin/dashboard";
        }

        if (role.equals("DOCTOR")) {
            return "redirect:/doctor/dashboard";
        }

        return "redirect:/patient/dashboard";
    }

    @GetMapping("/redirect-by-role")
    public String redirectByRole(HttpSession session) {
        String role = (String) session.getAttribute("currentUserRole");

        if (role == null) {
            return "redirect:/login";
        }

        if (role.equals("ADMIN")) {
            return "redirect:/admin/dashboard";
        }

        if (role.equals("DOCTOR")) {
            return "redirect:/doctor/dashboard";
        }


        return "redirect:/patient/dashboard";
    }

    @GetMapping("/patient/dashboard")
    public String patientDashboard() {
        return "dashboard/patient";
    }

    @GetMapping("/doctor/dashboard")
    public String doctorDashboard() {
        return "dashboard/doctor";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "dashboard/admin";
    }
}