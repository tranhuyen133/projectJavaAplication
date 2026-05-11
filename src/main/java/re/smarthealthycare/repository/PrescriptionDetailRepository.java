package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.model.entity.PrescriptionDetail;

import java.util.List;

public interface PrescriptionDetailRepository extends JpaRepository<PrescriptionDetail, Long> {

    List<PrescriptionDetail> findByPrescription(Prescription prescription);

    @Query("""
            SELECT pd
            FROM PrescriptionDetail pd
            JOIN FETCH pd.medicine m
            WHERE pd.prescription = :prescription
            """)
    List<PrescriptionDetail> findByPrescriptionWithMedicine(Prescription prescription);
}