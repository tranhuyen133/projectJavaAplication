package re.smarthealthycare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.AppointmentStatus;
import re.smarthealthycare.model.entity.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusNot(
            User doctor,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            AppointmentStatus status
    );

    @Query("""
            SELECT a.appointmentTime
            FROM Appointment a
            WHERE a.doctor = :doctor
            AND a.appointmentDate = :appointmentDate
            AND a.status <> :cancelledStatus
            """)
    List<LocalTime> findBookedTimesByDoctorAndDate(
            User doctor,
            LocalDate appointmentDate,
            AppointmentStatus cancelledStatus
    );

    List<Appointment> findByPatientOrderByIdAsc(User patient);

    List<Appointment> findByDoctorAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
            User doctor,
            AppointmentStatus status
    );

    @Query("""
            SELECT a
            FROM Appointment a
            WHERE a.status = :status
            AND (
                a.appointmentDate < :today
                OR (
                    a.appointmentDate = :today
                    AND a.appointmentTime < :nowTime
                )
            )
            """)
    List<Appointment> findExpiredPendingAppointments(
            AppointmentStatus status,
            LocalDate today,
            LocalTime nowTime
    );
}