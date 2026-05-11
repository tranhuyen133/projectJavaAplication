package re.smarthealthycare.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ExaminationRequest {

    @NotBlank(message = "Vui lòng nhập triệu chứng")
    private String symptoms;

    @NotBlank(message = "Vui lòng nhập chẩn đoán")
    private String diagnosis;

    private String note;

    private List<Long> medicineIds = new ArrayList<>();

    private List<Integer> quantities = new ArrayList<>();

    private List<String> instructions = new ArrayList<>();
}