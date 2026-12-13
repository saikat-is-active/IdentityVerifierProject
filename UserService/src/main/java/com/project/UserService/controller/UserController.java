package com.project.UserService.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.UserService.dto.LoginRequestDTO;
import com.project.UserService.dto.LoginResponseDTO;
import com.project.UserService.dto.RegistrationRequestDTO;
import com.project.UserService.model.User;
import com.project.UserService.service.UserService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/auth/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequestDTO registrationRequestDTO) {
        System.out.println("Controller");
        if (userService.registerNewUser(registrationRequestDTO)) {
            return new ResponseEntity<>(Map.of("message", "Registration Successfull!"), HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequestDTO loginRequestDTO, HttpServletResponse response) {
        System.out.println("Login Controller Invoked!");
        LoginResponseDTO loginResponseDTO = userService.loginUser(loginRequestDTO, response);
        return new ResponseEntity<>(Map.of(
                "accessToken", loginResponseDTO.getAccessToken(),
                "expirsesIn", 900,
                "id", loginResponseDTO.getId(),
                "firstName", loginResponseDTO.getFirstName(),
                "lastName", loginResponseDTO.getLastName()), HttpStatus.OK);

    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refreshToken(@CookieValue("refresh_token") String refreshToken,
            HttpServletResponse response) {
        System.out.println("Refresh Controller Invoked");
        LoginResponseDTO loginResponseDTO = userService.rotate(refreshToken, response);
        return new ResponseEntity<>(Map.of(
                "accessToken", loginResponseDTO.getAccessToken(),
                "expirsesIn", 900,
                "id", loginResponseDTO.getId(),
                "firstName", loginResponseDTO.getFirstName(),
                "lastName", loginResponseDTO.getLastName()), HttpStatus.OK);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<?> logoutUser(@CookieValue(value = "refresh_token", required = false) String refreshToken, HttpServletResponse response) {
        userService.logoutUser(refreshToken, response);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/auth/verify")
    public ResponseEntity<?> verifyUser(@RequestParam String keycloakId)
    {
        try
        {
            userService.verifyUser(keycloakId);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        catch(Exception e)
        {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable long id)
    {
        User user =  userService.getUserById(id);
        return new ResponseEntity<>(Map.of("user", user), HttpStatus.OK);
    }
}
