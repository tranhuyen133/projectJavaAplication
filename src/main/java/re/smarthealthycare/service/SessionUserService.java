package re.smarthealthycare.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class SessionUserService {

    private final UserRepository userRepository;

    public User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("currentUserId");

        if (userId == null) {
            throw new RuntimeException("Bạn chưa đăng nhập");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }
}