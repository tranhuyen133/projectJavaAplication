package re.smarthealthycare.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import re.smarthealthycare.model.dto.MedicineRequest;
import re.smarthealthycare.model.entity.Medicine;
import re.smarthealthycare.repository.MedicineRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public List<Medicine> getAllActiveMedicines() {
        return medicineRepository.findByActiveTrueOrderByIdDesc();
    }

    public Medicine getMedicineById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));
    }

    public Medicine createMedicine(MedicineRequest request) {
        if (medicineRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException("Tên thuốc đã tồn tại");
        }

        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .unit(request.getUnit())
                .description(request.getDescription())
                .stockQuantity(request.getStockQuantity())
                .price(request.getPrice())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        return medicineRepository.save(medicine);
    }

    public Medicine updateMedicine(Long id, MedicineRequest request) {
        Medicine medicine = getMedicineById(id);

        medicine.setName(request.getName());
        medicine.setUnit(request.getUnit());
        medicine.setDescription(request.getDescription());
        medicine.setStockQuantity(request.getStockQuantity());
        medicine.setPrice(request.getPrice());

        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        Medicine medicine = getMedicineById(id);

        // Xóa mềm để sau này CORE-06, CORE-08 vẫn giữ lịch sử kê đơn
        medicine.setActive(false);

        medicineRepository.save(medicine);
    }
}