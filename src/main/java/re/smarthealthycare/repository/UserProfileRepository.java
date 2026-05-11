package re.smarthealthycare.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.model.entity.UserProfile;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUser(User user);
}