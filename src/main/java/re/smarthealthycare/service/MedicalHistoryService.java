package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import re.smarthealthycare.model.entity.*;
import re.smarthealthycare.repository.MedicalRecordRepository;
import re.smarthealthycare.repository.PrescriptionDetailRepository;
import re.smarthealthycare.repository.PrescriptionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;

    public List<MedicalRecord> getHistoryByPatient(User patient) {
        if (patient.getRole() != Role.PATIENT) {
            throw new RuntimeException("Chỉ bệnh nhân mới được xem lịch sử khám của mình");
        }

        return medicalRecordRepository.findHistoryByPatient(patient);
    }

    public MedicalRecord getRecordDetail(Long recordId, User patient) {
        if (patient.getRole() != Role.PATIENT) {
            throw new RuntimeException("Chỉ bệnh nhân mới được xem hồ sơ bệnh án");
        }

        return medicalRecordRepository.findDetailByIdAndPatient(recordId, patient)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ khám"));
    }

    public Prescription getPrescriptionByRecord(MedicalRecord medicalRecord) {
        return prescriptionRepository.findByMedicalRecord(medicalRecord)
                .orElse(null);
    }

    public List<PrescriptionDetail> getPrescriptionDetails(Prescription prescription) {
        if (prescription == null) {
            return List.of();
        }

        return prescriptionDetailRepository.findByPrescriptionWithMedicine(prescription);
    }
}