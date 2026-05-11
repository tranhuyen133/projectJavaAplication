package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import re.smarthealthycare.model.dto.LoginResponse;
import re.smarthealthycare.model.dto.RegisterRequest;
import re.smarthealthycare.model.entity.DoctorProfile;
import re.smarthealthycare.model.entity.Role;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.model.entity.UserProfile;
import re.smarthealthycare.repository.DoctorProfileRepository;
import re.smarthealthycare.repository.UserProfileRepository;
import re.smarthealthycare.repository.UserRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(hashedPassword)
                .role(request.getRole())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        UserProfile profile = UserProfile.builder()
                .user(savedUser)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .build();

        userProfileRepository.save(profile);

        if (savedUser.getRole() == Role.DOCTOR) {
            DoctorProfile doctorProfile = DoctorProfile.builder()
                    .user(savedUser)
                    .specialty("Chưa cập nhật")
                    .degree("Chưa cập nhật")
                    .workplace("Chưa cập nhật")
                    .yearsOfExperience(0)
                    .build();

            doctorProfileRepository.save(doctorProfile);
        }

        return LoginResponse.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .message("Đăng ký thành công")
                .build();
    }

    public User login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email hoặc mật khẩu không đúng"));

        if (!user.getActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new RuntimeException("Email hoặc mật khẩu không đúng");
        }

        return user;
    }

    public LoginResponse getCurrentUser(User user) {
        return LoginResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .message("Đang đăng nhập")
                .build();
    }
}