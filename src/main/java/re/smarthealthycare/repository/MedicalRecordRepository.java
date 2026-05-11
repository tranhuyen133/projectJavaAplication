package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.MedicalRecord;
import re.smarthealthycare.model.entity.User;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    boolean existsByAppointment(Appointment appointment);

    @Query("""
            SELECT mr
            FROM MedicalRecord mr
            JOIN FETCH mr.appointment a
            JOIN FETCH mr.patient p
            JOIN FETCH mr.doctor d
            JOIN FETCH a.specialty s
            WHERE mr.patient = :patient
            ORDER BY mr.createdAt DESC
            """)
    List<MedicalRecord> findHistoryByPatient(User patient);

    @Query("""
            SELECT mr
            FROM MedicalRecord mr
            JOIN FETCH mr.appointment a
            JOIN FETCH mr.patient p
            JOIN FETCH mr.doctor d
            JOIN FETCH a.specialty s
            WHERE mr.id = :recordId
            AND mr.patient = :patient
            """)
    Optional<MedicalRecord> findDetailByIdAndPatient(Long recordId, User patient);
}