package re.smarthealthycare.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import re.smarthealthycare.model.dto.UpdateProfileRequest;
import re.smarthealthycare.model.entity.DoctorProfile;
import re.smarthealthycare.model.entity.Role;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.model.entity.UserProfile;
import re.smarthealthycare.repository.DoctorProfileRepository;
import re.smarthealthycare.repository.UserProfileRepository;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository userProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    public Map<String, Object> getMyProfile(User user) {
        UserProfile profile = userProfileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", user.getId());
        result.put("email", user.getEmail());
        result.put("role", user.getRole());
        result.put("fullName", profile.getFullName());
        result.put("phone", profile.getPhone());
        result.put("address", profile.getAddress());
        result.put("dateOfBirth", profile.getDateOfBirth());
        result.put("gender", profile.getGender());

        if (user.getRole() == Role.DOCTOR) {
            DoctorProfile doctorProfile = doctorProfileRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ bác sĩ"));

            result.put("specialty", doctorProfile.getSpecialty());
            result.put("degree", doctorProfile.getDegree());
            result.put("workplace", doctorProfile.getWorkplace());
            result.put("yearsOfExperience", doctorProfile.getYearsOfExperience());
        }

        return result;
    }

    public Map<String, Object> updateMyProfile(User user, UpdateProfileRequest request) {
        UserProfile profile = userProfileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile"));

        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());

        userProfileRepository.save(profile);

        if (user.getRole() == Role.DOCTOR) {
            DoctorProfile doctorProfile = doctorProfileRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ bác sĩ"));

            doctorProfile.setSpecialty(request.getSpecialty());
            doctorProfile.setDegree(request.getDegree());
            doctorProfile.setWorkplace(request.getWorkplace());
            doctorProfile.setYearsOfExperience(request.getYearsOfExperience());

            doctorProfileRepository.save(doctorProfile);
        }

        return getMyProfile(user);
    }
}