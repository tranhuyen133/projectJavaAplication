package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.smarthealthycare.model.entity.Medicine;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByActiveTrueOrderByIdDesc();

    boolean existsByNameIgnoreCase(String name);
}