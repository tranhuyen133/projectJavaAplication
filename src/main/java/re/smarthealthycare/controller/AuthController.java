package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.LoginResponse;
import re.smarthealthycare.model.dto.RegisterRequest;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.AuthService;
import re.smarthealthycare.service.SessionUserService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SessionUserService sessionUserService;

    @PostMapping("/register")
    public LoginResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/me")
    public LoginResponse me(HttpSession session) {
        User user = sessionUserService.getCurrentUser(session);
        return authService.getCurrentUser(user);
    }
}