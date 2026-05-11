package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.smarthealthycare.model.entity.Medicine;
import re.smarthealthycare.model.entity.Prescription;
import re.smarthealthycare.model.entity.PrescriptionDetail;
import re.smarthealthycare.model.entity.PrescriptionStatus;
import re.smarthealthycare.repository.MedicineRepository;
import re.smarthealthycare.repository.PrescriptionDetailRepository;
import re.smarthealthycare.repository.PrescriptionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DispenseService {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final MedicineRepository medicineRepository;

    public List<Prescription> getWaitingPrescriptions() {
        return prescriptionRepository.findByStatusWithMedicalRecord(PrescriptionStatus.WAITING_DISPENSE);
    }

    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepository.findAllWithMedicalRecordOrderByCreatedAtDesc();
    }

    public Prescription getPrescriptionById(Long prescriptionId) {
        return prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc"));
    }

    public List<PrescriptionDetail> getPrescriptionDetails(Prescription prescription) {
        return prescriptionDetailRepository.findByPrescriptionWithMedicine(prescription);
    }

    @Transactional
    public void confirmDispense(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc"));

        if (prescription.getStatus() != PrescriptionStatus.WAITING_DISPENSE) {
            throw new RuntimeException("Chỉ đơn thuốc đang Chờ cấp phát mới được xác nhận phát thuốc");
        }

        List<PrescriptionDetail> details =
                prescriptionDetailRepository.findByPrescriptionWithMedicine(prescription);

        if (details.isEmpty()) {
            throw new RuntimeException("Đơn thuốc không có thuốc để cấp phát");
        }

        // Bước 1: Kiểm tra toàn bộ tồn kho trước
        for (PrescriptionDetail detail : details) {
            Medicine medicine = detail.getMedicine();

            if (!medicine.getActive()) {
                throw new RuntimeException("Thuốc " + medicine.getName() + " đã bị ngừng sử dụng");
            }

            if (medicine.getStockQuantity() < detail.getQuantity()) {
                throw new RuntimeException(
                        "Không đủ tồn kho thuốc " + medicine.getName()
                                + ". Cần: " + detail.getQuantity()
                                + ", hiện còn: " + medicine.getStockQuantity()
                );
            }
        }

        // Bước 2: Nếu tất cả đủ thì mới trừ kho
        for (PrescriptionDetail detail : details) {
            Medicine medicine = detail.getMedicine();

            medicine.setStockQuantity(medicine.getStockQuantity() - detail.getQuantity());
            medicineRepository.save(medicine);
        }

        // Bước 3: Cập nhật trạng thái đơn thuốc
        prescription.setStatus(PrescriptionStatus.DISPENSED);
        prescriptionRepository.save(prescription);
    }
}