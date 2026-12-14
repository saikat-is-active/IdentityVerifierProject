package com.project.UserService.serviceImpl;

import com.project.UserService.enums.UserStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.project.UserService.dto.KeycloakTokenResponse;
import com.project.UserService.dto.LoginRequestDTO;
import com.project.UserService.dto.LoginResponseDTO;
import com.project.UserService.dto.RegistrationRequestDTO;
import com.project.UserService.dto.VerifierDto;
import com.project.UserService.enums.UserRole;
import com.project.UserService.errorHandler.DuplicateUserException;
import com.project.UserService.errorHandler.KeyCloakServerError;
import com.project.UserService.errorHandler.UserNotFoundException;
import com.project.UserService.feignClient.UserInterface;
import com.project.UserService.model.User;
import com.project.UserService.repositories.UserRepo;
import com.project.UserService.service.UserService;
import com.project.UserService.utils.JwtUtil;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

        private final UserRepo userRepo;
        private final RestClient restClient;
        private final JwtUtil jwtUtil;
        private final UserInterface userInterface;

        @Value("${keycloak.realm}")
        private String realmName;

        @Value("${keycloak.client-secret}")
        private String clientSecret;

        @Value("${keycloak.token-uri}")
        private String token_uri;

        @Value("${keycloak.client-id}")
        private String client_id;

        // New registration
        @Override
        public boolean registerNewUser(RegistrationRequestDTO dto) {

                if (userRepo.findByEmail(dto.getEmail()) != null) {
                        throw new DuplicateUserException(
                                "User Already Exist With this Credentials!"
                        );
                }

                User newUser = new User();

                newUser.setFirstName(dto.getFirstName());
                newUser.setLastName(dto.getLastName());
                newUser.setDateOfBirth(dto.getDateOfbirth());
                newUser.setContactNo(dto.getContactNo());
                newUser.setEmail(dto.getEmail());
                newUser.setRole(UserRole.USER);

                newUser.setStatus(UserStatus.PENDING_APPROVAL);
                newUser.setAccountActive(false);
                newUser.setVerified(false);

                User savedUser = userRepo.save(newUser);

                if (savedUser != null) {
                        userInterface.addUserDetails(savedUser.getId());
                        return true;
                }

                return false;
        }

        // Login method
        @Override
        public LoginResponseDTO loginUser(
                LoginRequestDTO loginRequestDTO,
                HttpServletResponse response
        ) {

                KeycloakTokenResponse tokenResponse =
                        verifyViaKeycloak("login", "", loginRequestDTO);

                if (tokenResponse == null) {
                        throw new KeyCloakServerError(
                                "Something Error Occurred in Keycloak!"
                        );
                }

                Claims claims = jwtUtil.extractClaims(
                        tokenResponse.getAccessToken()
                );

                String keycloakUserId = claims.getSubject();

                User user = userRepo.findByKeycloakUserId(keycloakUserId)
                        .orElseThrow(() ->
                                new UserNotFoundException("User not found!")
                        );

                Boolean emailVerified =
                        claims.get("email_verified", Boolean.class);

                if (!Boolean.TRUE.equals(emailVerified)) {
                        throw new RuntimeException(
                                "Please verify your email before logging in."
                        );
                }

                if (user.getStatus() == UserStatus.PENDING_ACTIVATION) {
                        user.setVerified(true);
                        user.setAccountActive(true);
                        user.setStatus(UserStatus.ACTIVE);

                        userRepo.save(user);
                }

                if (user.getStatus() != UserStatus.ACTIVE
                        || !user.isAccountActive()
                        || !user.isVerified()) {

                        throw new RuntimeException(
                                "Your account is not active. Please contact the administrator."
                        );
                }

                issueOrRemoveRefreshToken(
                        response,
                        tokenResponse.getRefreshToken(),
                        7 * 86400
                );

                return LoginResponseDTO.builder()
                        .accessToken(tokenResponse.getAccessToken())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .id(user.getId())
                        .role(user.getRole())
                        .build();
        }

        // Refresh token rotation
        @Override
        public LoginResponseDTO rotate(
                String refreshToken,
                HttpServletResponse response
        ) {

                KeycloakTokenResponse tokenResponse =
                        verifyViaKeycloak("refresh", refreshToken, null);

                if (tokenResponse == null) {
                        throw new KeyCloakServerError(
                                "Something Error Occurred in Keycloak!"
                        );
                }

                Claims claims = jwtUtil.extractClaims(
                        tokenResponse.getAccessToken()
                );

                String keycloakUserId = claims.getSubject();

                User user = userRepo.findByKeycloakUserId(keycloakUserId)
                        .orElseThrow(() ->
                                new UserNotFoundException("User not found!")
                        );

                if (user.getStatus() != UserStatus.ACTIVE
                        || !user.isAccountActive()
                        || !user.isVerified()) {

                        throw new UserNotFoundException(
                                "User does not exist or is not verified!"
                        );
                }

                issueOrRemoveRefreshToken(
                        response,
                        tokenResponse.getRefreshToken(),
                        7 * 86400
                );

                return LoginResponseDTO.builder()
                        .accessToken(tokenResponse.getAccessToken())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .id(user.getId())
                        .role(user.getRole())
                        .build();
        }

        // Logout method
        public void logoutUser(String refreshToken, HttpServletResponse response) {
                if (refreshToken != null) {
                        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

                        form.add("client_id", client_id);
                        form.add("client_secret", clientSecret);
                        form.set("refresh_token", refreshToken);
                        String logoutUrl = "http://localhost:8080/realms/user-service/protocol/openid-connect/logout";
                        restClient.post()
                                        .uri(logoutUrl)
                                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                                        .body(form)
                                        .retrieve()
                                        .toBodilessEntity();
                }
                issueOrRemoveRefreshToken(response, "", 0);
        }

        // Refresh token issuer
        private void issueOrRemoveRefreshToken(HttpServletResponse response, String refreshToken, long maxAgeSeconds) {
                ResponseCookie cookie = ResponseCookie
                                .from("refresh_token", refreshToken)
                                .httpOnly(true)
                                .secure(true)
                                .sameSite("Strict")
                                .path("/api/v1/user")
                                .maxAge(maxAgeSeconds)
                                .build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        }

        // Keycloak Verification
        private KeycloakTokenResponse verifyViaKeycloak(String purpose, String refreshToken,
                        LoginRequestDTO loginRequestDTO) {
                MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

                form.add("client_id", client_id);
                form.add("client_secret", clientSecret);
                if (purpose.equalsIgnoreCase("refresh")) {
                        form.add("grant_type", "refresh_token");
                        form.add("refresh_token", refreshToken);
                } else {
                        form.add("grant_type", "password");
                        form.add("username",
                                        loginRequestDTO.getEmail());

                        form.add("password",
                                        loginRequestDTO.getPassword());
                }

                KeycloakTokenResponse tokenResponse = restClient.post()
                                .uri(
                                                token_uri)
                                .contentType(
                                                MediaType.APPLICATION_FORM_URLENCODED)
                                .body(form)
                                .retrieve()
                                .body(
                                                KeycloakTokenResponse.class);
                return tokenResponse;
        }

        //Fetch User By Id
        public User getUserById(long id) {
                return userRepo.findById(id).orElseThrow();
        }


        @Override
        public void updateEmployeeDetails(
                Long userId,
                String employeeId,
                String department,
                String keycloakUserId
        ) {

                User user = userRepo.findById(userId)
                        .orElseThrow(() ->
                                new UserNotFoundException("User not found: " + userId)
                        );

                if (user.getStatus() != UserStatus.PENDING_APPROVAL) {
                        throw new RuntimeException("User is not pending approval");
                }

                if (keycloakUserId == null || keycloakUserId.isBlank()) {
                        throw new IllegalArgumentException("Keycloak user ID is required");
                }

                user.setEmployeeId(employeeId);
                user.setDepartment(department);
                user.setKeycloakUserId(keycloakUserId);

                user.setStatus(UserStatus.PENDING_ACTIVATION);
                user.setAccountActive(false);
                user.setVerified(false);

                userRepo.save(user);
        }
}
