package re.smarthealthycare.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import re.smarthealthycare.model.entity.DoctorProfile;
import re.smarthealthycare.model.entity.LabTestType;
import re.smarthealthycare.model.entity.Medicine;
import re.smarthealthycare.model.entity.Role;
import re.smarthealthycare.model.entity.Specialty;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.model.entity.UserProfile;
import re.smarthealthycare.repository.DoctorProfileRepository;
import re.smarthealthycare.repository.LabTestTypeRepository;
import re.smarthealthycare.repository.MedicineRepository;
import re.smarthealthycare.repository.SpecialtyRepository;
import re.smarthealthycare.repository.UserProfileRepository;
import re.smarthealthycare.repository.UserRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    private final MedicineRepository medicineRepository;
    private final SpecialtyRepository specialtyRepository;
    private final LabTestTypeRepository labTestTypeRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // CORE-01 -> CORE-03: seed tài khoản demo
        createUserIfNotExists("patient@gmail.com", "123456", Role.PATIENT, "Nguyễn Văn Bệnh Nhân");
        createUserIfNotExists("admin@gmail.com", "123456", Role.ADMIN, "Lê Văn Admin");

        // CORE-04 + CORE-05: seed chuyên khoa trước, sau đó seed bác sĩ theo chuyên khoa
        seedSpecialties();
        seedLabTestTypes();
        seedMedicines();

        // ================= TIM MẠCH =================
        createDoctorIfNotExists(
                "timmach1@gmail.com",
                "123456",
                "Nguyễn Văn Tim Mạch",
                "Tim mạch"
        );

        createDoctorIfNotExists(
                "timmach2@gmail.com",
                "123456",
                "Trần Văn Tim Mạch",
                "Tim mạch"
        );

        createDoctorIfNotExists(
                "timmach3@gmail.com",
                "123456",
                "Lê Văn Tim Mạch",
                "Tim mạch"
        );

// ================= DA LIỄU =================
        createDoctorIfNotExists(
                "dalieu1@gmail.com",
                "123456",
                "Bác sĩ Da Liễu A",
                "Da liễu"
        );

        createDoctorIfNotExists(
                "dalieu2@gmail.com",
                "123456",
                "Bác sĩ Da Liễu B",
                "Da liễu"
        );

        createDoctorIfNotExists(
                "dalieu3@gmail.com",
                "123456",
                "Bác sĩ Da Liễu C",
                "Da liễu"
        );

// ================= NHI KHOA =================
        createDoctorIfNotExists(
                "nhikhoa1@gmail.com",
                "123456",
                "Bác sĩ Nhi Khoa A",
                "Nhi khoa"
        );

        createDoctorIfNotExists(
                "nhikhoa2@gmail.com",
                "123456",
                "Bác sĩ Nhi Khoa B",
                "Nhi khoa"
        );

        createDoctorIfNotExists(
                "nhikhoa3@gmail.com",
                "123456",
                "Bác sĩ Nhi Khoa C",
                "Nhi khoa"
        );

// ================= NỘI TỔNG QUÁT =================
        createDoctorIfNotExists(
                "noi1@gmail.com",
                "123456",
                "Bác sĩ Nội Tổng Quát A",
                "Nội tổng quát"
        );

        createDoctorIfNotExists(
                "noi2@gmail.com",
                "123456",
                "Bác sĩ Nội Tổng Quát B",
                "Nội tổng quát"
        );

        createDoctorIfNotExists(
                "noi3@gmail.com",
                "123456",
                "Bác sĩ Nội Tổng Quát C",
                "Nội tổng quát"
        );
    }

    private void createUserIfNotExists(String email, String rawPassword, Role role, String fullName) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(role)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        UserProfile profile = UserProfile.builder()
                .user(savedUser)
                .fullName(fullName)
                .phone("0900000000")
                .address("Hà Nội")
                .gender("Nam")
                .build();

        userProfileRepository.save(profile);
    }

    private void createDoctorIfNotExists(
            String email,
            String rawPassword,
            String fullName,
            String specialty
    ) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.DOCTOR)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        UserProfile profile = UserProfile.builder()
                .user(savedUser)
                .fullName(fullName)
                .phone("0900000000")
                .address("Hà Nội")
                .gender("Nam")
                .build();

        userProfileRepository.save(profile);

        DoctorProfile doctorProfile = DoctorProfile.builder()
                .user(savedUser)
                .specialty(specialty)
                .degree("Bác sĩ chuyên khoa I")
                .workplace("Bệnh viện Demo")
                .yearsOfExperience(5)
                .build();

        doctorProfileRepository.save(doctorProfile);
    }

    private void seedSpecialties() {
        createSpecialtyIfNotExists("Nội tổng quát", "Khám và điều trị bệnh nội khoa thông thường");
        createSpecialtyIfNotExists("Tim mạch", "Khám và điều trị bệnh về tim mạch");
        createSpecialtyIfNotExists("Da liễu", "Khám và điều trị bệnh về da");
        createSpecialtyIfNotExists("Nhi khoa", "Khám và điều trị bệnh trẻ em");
        createSpecialtyIfNotExists("Tai mũi họng", "Khám và điều trị bệnh tai mũi họng");
    }

    private void createSpecialtyIfNotExists(String name, String description) {
        if (specialtyRepository.existsByNameIgnoreCase(name)) {
            return;
        }

        Specialty specialty = Specialty.builder()
                .name(name)
                .description(description)
                .build();

        specialtyRepository.save(specialty);
    }

    private void seedLabTestTypes() {
        createLabTestTypeIfNotExists("Xét nghiệm máu", "Kiểm tra các chỉ số máu cơ bản");
        createLabTestTypeIfNotExists("Xét nghiệm nước tiểu", "Kiểm tra chỉ số nước tiểu");
        createLabTestTypeIfNotExists("X-quang", "Chụp X-quang chẩn đoán hình ảnh");
        createLabTestTypeIfNotExists("Siêu âm", "Siêu âm tổng quát");
        createLabTestTypeIfNotExists("Điện tim", "Kiểm tra hoạt động điện của tim");
    }

    private void createLabTestTypeIfNotExists(String name, String description) {
        if (labTestTypeRepository.existsByNameIgnoreCase(name)) {
            return;
        }

        LabTestType labTestType = LabTestType.builder()
                .name(name)
                .description(description)
                .build();

        labTestTypeRepository.save(labTestType);
    }

    private void seedMedicines() {
        createMedicineIfNotExists("Paracetamol", "Viên", "Thuốc hạ sốt, giảm đau", 100, 2000.0);
        createMedicineIfNotExists("Amoxicillin", "Viên", "Kháng sinh điều trị nhiễm khuẩn", 80, 5000.0);
        createMedicineIfNotExists("Vitamin C", "Viên", "Bổ sung vitamin C", 150, 1000.0);
        createMedicineIfNotExists("Efferalgan", "Viên sủi", "Giảm đau, hạ sốt", 60, 6000.0);
    }

    private void createMedicineIfNotExists(
            String name,
            String unit,
            String description,
            Integer stockQuantity,
            Double price
    ) {
        if (medicineRepository.existsByNameIgnoreCase(name)) {
            return;
        }

        Medicine medicine = Medicine.builder()
                .name(name)
                .unit(unit)
                .description(description)
                .stockQuantity(stockQuantity)
                .price(price)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        medicineRepository.save(medicine);
    }
}