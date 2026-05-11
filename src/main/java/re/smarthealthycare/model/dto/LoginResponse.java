package re.smarthealthycare.model.dto;


import lombok.*;
import re.smarthealthycare.model.entity.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private Long userId;

    private String email;

    private Role role;

    private String message;
}
