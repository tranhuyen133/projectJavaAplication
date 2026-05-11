package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.UpdateProfileRequest;
import re.smarthealthycare.model.entity.Role;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.ProfileService;
import re.smarthealthycare.service.SessionUserService;

import java.time.LocalDate;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProfileViewController {

    private final ProfileService profileService;
    private final SessionUserService sessionUserService;

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = sessionUserService.getCurrentUser(session);
        Map<String, Object> profile = profileService.getMyProfile(user);

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName((String) profile.get("fullName"));
        request.setPhone((String) profile.get("phone"));
        request.setAddress((String) profile.get("address"));
        request.setDateOfBirth((LocalDate) profile.get("dateOfBirth"));
        request.setGender((String) profile.get("gender"));

        if (user.getRole() == Role.DOCTOR) {
            request.setSpecialty((String) profile.get("specialty"));
            request.setDegree((String) profile.get("degree"));
            request.setWorkplace((String) profile.get("workplace"));
            request.setYearsOfExperience((Integer) profile.get("yearsOfExperience"));
        }

        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        model.addAttribute("updateProfileRequest", request);

        return "profile/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            HttpSession session,
            @ModelAttribute UpdateProfileRequest request
    ) {
        User user = sessionUserService.getCurrentUser(session);
        profileService.updateMyProfile(user, request);

        return "redirect:/profile?success=true";
    }
}