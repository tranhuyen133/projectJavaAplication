package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.AuthService;

@Controller
@RequiredArgsConstructor
public class LoginViewController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {
        try {
            User user = authService.login(username, password);

            session.setAttribute("currentUserId", user.getId());
            session.setAttribute("currentUserEmail", user.getEmail());
            session.setAttribute("currentUserRole", user.getRole().name());

            if (user.getRole().name().equals("ADMIN")) {
                return "redirect:/admin/dashboard";
            }

            if (user.getRole().name().equals("DOCTOR")) {
                return "redirect:/doctor/dashboard";
            }

            return "redirect:/patient/dashboard";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}