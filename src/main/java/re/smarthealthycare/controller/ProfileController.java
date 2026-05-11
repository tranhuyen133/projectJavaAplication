package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.UpdateProfileRequest;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.ProfileService;
import re.smarthealthycare.service.SessionUserService;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final SessionUserService sessionUserService;

    @GetMapping("/me")
    public Map<String, Object> getMyProfile(HttpSession session) {
        User user = sessionUserService.getCurrentUser(session);
        return profileService.getMyProfile(user);
    }

    @PutMapping("/me")
    public Map<String, Object> updateMyProfile(
            HttpSession session,
            @RequestBody UpdateProfileRequest request
    ) {
        User user = sessionUserService.getCurrentUser(session);
        return profileService.updateMyProfile(user, request);
    }
}