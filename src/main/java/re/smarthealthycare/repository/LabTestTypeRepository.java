package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.smarthealthycare.model.entity.LabTestType;

public interface LabTestTypeRepository extends JpaRepository<LabTestType, Long> {

    boolean existsByNameIgnoreCase(String name);
}