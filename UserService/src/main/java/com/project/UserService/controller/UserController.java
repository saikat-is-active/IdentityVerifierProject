package com.project.UserService.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.UserService.dto.LoginRequestDTO;
import com.project.UserService.dto.RegistrationRequestDTO;
import com.project.UserService.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/auth/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequestDTO registrationRequestDTO)
    {
        System.out.println("Controller");
        if(userService.registerNewUser(registrationRequestDTO))
        {
            return new ResponseEntity<>(Map.of("message", "Registration Successfull!"), HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequestDTO loginRequestDTO)
    {
        System.out.println("Login Controller Invoked!");
        return new ResponseEntity<>(Map.of("data",userService.loginUser(loginRequestDTO)), HttpStatus.OK);
    }
}
