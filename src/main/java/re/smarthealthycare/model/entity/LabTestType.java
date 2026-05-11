package re.smarthealthycare.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lab_test_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabTestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(length = 255)
    private String description;
}