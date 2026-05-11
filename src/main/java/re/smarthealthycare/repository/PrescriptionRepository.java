package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import re.smarthealthycare.model.entity.MedicalRecord;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.model.entity.PrescriptionStatus;

import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByStatusOrderByCreatedAtDesc(PrescriptionStatus status);

    Optional<Prescription> findByMedicalRecord(MedicalRecord medicalRecord);

    @Query("""
            SELECT p
            FROM Prescription p
            JOIN FETCH p.medicalRecord mr
            JOIN FETCH mr.appointment a
            JOIN FETCH mr.patient patient
            JOIN FETCH mr.doctor doctor
            ORDER BY p.createdAt DESC
            """)
    List<Prescription> findAllWithMedicalRecordOrderByCreatedAtDesc();

    @Query("""
            SELECT p
            FROM Prescription p
            JOIN FETCH p.medicalRecord mr
            JOIN FETCH mr.appointment a
            JOIN FETCH mr.patient patient
            JOIN FETCH mr.doctor doctor
            WHERE p.status = :status
            ORDER BY p.createdAt DESC
            """)
    List<Prescription> findByStatusWithMedicalRecord(PrescriptionStatus status);
}