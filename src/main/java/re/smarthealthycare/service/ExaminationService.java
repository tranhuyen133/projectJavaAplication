package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.smarthealthycare.model.dto.ExaminationRequest;
import re.smarthealthycare.model.entity.*;
import re.smarthealthycare.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExaminationService {

    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;

    public List<Appointment> getPendingAppointmentsForDoctor(User doctor) {
        if (doctor.getRole() != Role.DOCTOR) {
            throw new RuntimeException("Chỉ bác sĩ mới được xem danh sách chờ khám");
        }

        return appointmentRepository.findByDoctorAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
                doctor,
                AppointmentStatus.PENDING
        );
    }

    public Appointment getAppointmentForDoctor(Long appointmentId, User doctor) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám"));

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("Bạn không được tiếp nhận lịch khám này");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new RuntimeException("Chỉ được khám lịch đang ở trạng thái Chờ khám");
        }

        return appointment;
    }

    public List<Medicine> getActiveMedicines() {
        return medicineRepository.findByActiveTrueOrderByIdDesc();
    }

    @Transactional
    public void completeExamination(Long appointmentId, User doctor, ExaminationRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám"));

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("Bạn không được khám lịch này");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new RuntimeException("Lịch khám này không còn ở trạng thái Chờ khám");
        }

        if (medicalRecordRepository.existsByAppointment(appointment)) {
            throw new RuntimeException("Lịch khám này đã có bệnh án");
        }

        // 1. Cập nhật lịch thành đã hoàn thành
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        // 2. Tạo bệnh án
        MedicalRecord medicalRecord = MedicalRecord.builder()
                .appointment(appointment)
                .patient(appointment.getPatient())
                .doctor(doctor)
                .symptoms(request.getSymptoms())
                .diagnosis(request.getDiagnosis())
                .note(request.getNote())
                .createdAt(LocalDateTime.now())
                .build();

        MedicalRecord savedRecord = medicalRecordRepository.save(medicalRecord);

        // 3. Tạo đơn thuốc trạng thái chờ cấp phát
        Prescription prescription = Prescription.builder()
                .medicalRecord(savedRecord)
                .status(PrescriptionStatus.WAITING_DISPENSE)
                .createdAt(LocalDateTime.now())
                .build();

        Prescription savedPrescription = prescriptionRepository.save(prescription);

        // 4. Tạo chi tiết đơn thuốc
        List<Long> medicineIds = request.getMedicineIds();
        List<Integer> quantities = request.getQuantities();
        List<String> instructions = request.getInstructions();

        for (int i = 0; i < medicineIds.size(); i++) {
            Long medicineId = medicineIds.get(i);

            if (medicineId == null) {
                continue;
            }

            Integer quantity = null;
            if (quantities != null && quantities.size() > i) {
                quantity = quantities.get(i);
            }

            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("Số lượng thuốc phải lớn hơn 0");
            }

            String instruction = "";
            if (instructions != null && instructions.size() > i) {
                instruction = instructions.get(i);
            }

            Medicine medicine = medicineRepository.findById(medicineId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));

            if (!medicine.getActive()) {
                throw new RuntimeException("Thuốc " + medicine.getName() + " đã bị ngừng sử dụng");
            }

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(savedPrescription)
                    .medicine(medicine)
                    .quantity(quantity)
                    .instruction(instruction)
                    .build();

            prescriptionDetailRepository.save(detail);
        }
    }
}