package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.AppointmentStatus;
import re.smarthealthycare.repository.AppointmentRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentCleanupService {

    private final AppointmentRepository appointmentRepository;

    @Scheduled(cron = "0 0 0 * * *")
    //
    @Transactional
    public void cancelExpiredAppointments() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        List<Appointment> expiredAppointments =
                appointmentRepository.findExpiredPendingAppointments(
                        AppointmentStatus.PENDING,
                        today,
                        now
                );

        for (Appointment appointment : expiredAppointments) {
            appointment.setStatus(AppointmentStatus.CANCELLED);
        }

        appointmentRepository.saveAll(expiredAppointments);

        System.out.println("Đã tự động hủy " + expiredAppointments.size() + " lịch khám quá hạn.");
    }
}