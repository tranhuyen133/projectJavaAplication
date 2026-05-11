package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.smarthealthycare.model.entity.Specialty;

public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {

    boolean existsByNameIgnoreCase(String name);
}