package re.smarthealthycare.model.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateProfileRequest {

    private String fullName;

    private String phone;

    private String address;

    private LocalDate dateOfBirth;

    private String gender;

    // Chỉ dùng cho bác sĩ
    private String specialty;

    private String degree;

    private String workplace;

    private Integer yearsOfExperience;
}
