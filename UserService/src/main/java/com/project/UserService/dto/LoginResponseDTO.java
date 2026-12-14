package com.project.UserService.dto;

import com.project.UserService.enums.UserRole;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponseDTO {
    private long id;
    private String firstName;
    private String lastName;
    private String accessToken;
    private UserRole role;
}
