package com.project.AdminService.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.project.AdminService.enums.Department;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponseDto {

    private Long userId;
    private String keycloakId;


    private String name;
    private String email;
    private String contactNo;
    private LocalDate dateOfBirth;

    private String department;
    private String role;

    private LocalDateTime requestedAt;
    private LocalDateTime verifiedAt;
}