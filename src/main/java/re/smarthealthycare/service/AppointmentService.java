package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.smarthealthycare.model.dto.AppointmentRequest;
import re.smarthealthycare.model.entity.*;
import re.smarthealthycare.repository.AppointmentRepository;
import re.smarthealthycare.repository.DoctorProfileRepository;
import re.smarthealthycare.repository.SpecialtyRepository;
import re.smarthealthycare.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final EmailService emailService;

    public List<Specialty> getAllSpecialties() {
        return specialtyRepository.findAll();
    }

    public List<DoctorProfile> getDoctorsBySpecialty(Long specialtyId) {
        if (specialtyId == null) {
            return List.of();
        }

        Specialty specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên khoa"));

        return doctorProfileRepository.findBySpecialtyIgnoreCase(specialty.getName());
    }

    public List<Appointment> getMyAppointments(User patient) {
        return appointmentRepository.findByPatientOrderByIdAsc(patient);
    }

    public List<String> getBookedSlots(Long doctorId, LocalDate appointmentDate) {
        if (doctorId == null || appointmentDate == null) {
            return List.of();
        }

        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ"));

        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Người được chọn không phải bác sĩ");
        }

        return appointmentRepository
                .findBookedTimesByDoctorAndDate(
                        doctor,
                        appointmentDate,
                        AppointmentStatus.CANCELLED
                )
                .stream()
                .map(LocalTime::toString)
                .toList();
    }

    @Transactional
    public Appointment createAppointment(User patient, AppointmentRequest request) {

        if (patient.getRole() != Role.PATIENT) {
            throw new RuntimeException("Chỉ bệnh nhân mới được đặt lịch khám");
        }

        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ"));

        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Người được chọn không phải bác sĩ");
        }

        Specialty specialty = specialtyRepository.findById(request.getSpecialtyId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên khoa"));

        DoctorProfile doctorProfile = doctorProfileRepository.findByUser(doctor)
                .orElseThrow(() -> new RuntimeException("Bác sĩ chưa có hồ sơ chuyên môn"));

        if (!doctorProfile.getSpecialty().equalsIgnoreCase(specialty.getName())) {
            throw new RuntimeException("Bác sĩ không thuộc chuyên khoa đã chọn");
        }

        LocalDateTime appointmentDateTime = LocalDateTime.of(
                request.getAppointmentDate(),
                request.getAppointmentTime()
        );

        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Không được đặt lịch vào ngày/giờ trong quá khứ");
        }

        boolean doctorBusy = appointmentRepository
                .existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        doctor,
                        request.getAppointmentDate(),
                        request.getAppointmentTime(),
                        AppointmentStatus.CANCELLED
                );

        if (doctorBusy) {
            throw new RuntimeException(
                    "Bác sĩ đã có lịch khám trong khung giờ này. Vui lòng chọn giờ khác."
            );
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .specialty(specialty)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .reason(request.getReason())
                .status(AppointmentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);

        emailService.sendAppointmentCreatedEmail(
                patient.getEmail(),
                doctor.getEmail(),
                specialty.getName(),
                savedAppointment.getAppointmentDate(),
                savedAppointment.getAppointmentTime()
        );

        return savedAppointment;
    }

    @Transactional
    public void cancelAppointment(User patient, Long appointmentId) {

        if (patient.getRole() != Role.PATIENT) {
            throw new RuntimeException("Chỉ bệnh nhân mới được hủy lịch khám");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám"));

        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Bạn không có quyền hủy lịch này");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new RuntimeException("Lịch khám này đã được hủy trước đó");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new RuntimeException("Không thể hủy lịch đã khám xong");
        }

        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
        );

        if (LocalDateTime.now().plusHours(24).isAfter(appointmentDateTime)) {
            throw new RuntimeException(
                    "Chỉ được hủy lịch trước giờ khám ít nhất 24 giờ"
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        appointmentRepository.save(appointment);
    }
}