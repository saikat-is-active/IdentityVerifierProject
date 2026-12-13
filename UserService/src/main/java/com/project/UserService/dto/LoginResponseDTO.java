package com.project.UserService.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponseDTO {
    private long id;
    private String firstName;
    private String lastName;
    private String accessToken;
}
