package com.project.UserService.service;

import org.springframework.stereotype.Service;

import com.project.UserService.dto.LoginRequestDTO;
import com.project.UserService.dto.LoginResponseDTO;
import com.project.UserService.dto.RegistrationRequestDTO;

@Service
public interface UserService {

    public boolean registerNewUser(RegistrationRequestDTO registrationRequestDTO);
    public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO);
    // public User getUserById(long id);
}
