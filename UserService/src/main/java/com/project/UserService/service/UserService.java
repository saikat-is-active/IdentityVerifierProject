package com.project.UserService.service;

import org.springframework.stereotype.Service;

import com.project.UserService.dto.LoginRequestDTO;
import com.project.UserService.dto.LoginResponseDTO;
import com.project.UserService.dto.RegistrationRequestDTO;
import com.project.UserService.dto.VerifierDto;
import com.project.UserService.model.User;

import jakarta.servlet.http.HttpServletResponse;

@Service
public interface UserService {

    public boolean registerNewUser(RegistrationRequestDTO registrationRequestDTO);

    public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO, HttpServletResponse response);

    public LoginResponseDTO rotate(String refreshToken, HttpServletResponse response);

    public void logoutUser(String refreshToken, HttpServletResponse response);

    public User getUserById(long id);
    void updateEmployeeDetails(
            Long userId,
            String employeeId,
            String department,
            String keycloakUserId
    );
}
