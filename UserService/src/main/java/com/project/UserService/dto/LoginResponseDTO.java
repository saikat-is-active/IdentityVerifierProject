package com.project.UserService.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
public class LoginResponseDTO {
    private String firstName;
    private String lastName;
    private String accessToken;
    private String refreshToken;
}
