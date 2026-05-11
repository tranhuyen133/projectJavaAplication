package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.smarthealthycare.model.entity.DoctorProfile;
import re.smarthealthycare.model.entity.User;

import java.util.List;
import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    Optional<DoctorProfile> findByUser(User user);

    List<DoctorProfile> findBySpecialtyIgnoreCase(String specialty);
}