package re.smarthealthycare.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class EmailService {

    @Async
    public void sendAppointmentCreatedEmail(
            String patientEmail,
            String doctorEmail,
            String specialtyName,
            LocalDate appointmentDate,
            LocalTime appointmentTime
    ) {
        System.out.println("===== EMAIL XÁC NHẬN ĐẶT LỊCH =====");
        System.out.println("Gửi đến bệnh nhân: " + patientEmail);
        System.out.println("Bác sĩ: " + doctorEmail);
        System.out.println("Chuyên khoa: " + specialtyName);
        System.out.println("Ngày khám: " + appointmentDate);
        System.out.println("Giờ khám: " + appointmentTime);
        System.out.println("Nội dung: Bạn đã đặt lịch khám thành công.");
        System.out.println("====================================");
    }
}