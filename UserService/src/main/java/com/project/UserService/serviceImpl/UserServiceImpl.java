package com.project.UserService.serviceImpl;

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
        public boolean registerNewUser(RegistrationRequestDTO registrationRequestDTO) {
                // UserRepresentation userRepresentation = new UserRepresentation();
                // userRepresentation.setEnabled(true);
                // userRepresentation.setEmail(registrationRequestDTO.getEmail());
                // userRepresentation.setUsername(registrationRequestDTO.getEmail());
                // userRepresentation.setFirstName(registrationRequestDTO.getFirstName());
                // userRepresentation.setLastName(registrationRequestDTO.getLastName());
                // System.out.println(-1);
                // CredentialRepresentation credentials = new CredentialRepresentation();
                // credentials.setType(CredentialRepresentation.PASSWORD);
                // credentials.setValue(registrationRequestDTO.getPassword());
                // credentials.setTemporary(false);
                // userRepresentation.setCredentials(List.of(credentials));
                // System.out.println(0);

                // Response response = keycloak
                // .realm(realmName)
                // .users()
                // .create(userRepresentation);
                // if (response.getStatus() == 201) {
                // String userId = CreatedResponseUtil.getCreatedId(response);
                // RoleRepresentation roles = keycloak
                // .realm(realmName)
                // .roles()
                // .get(UserRole.USER.toString())
                // .toRepresentation();
                // keycloak
                // .realm(realmName)
                // .users()
                // .get(userId)
                // .roles()
                // .realmLevel()
                // .add(List.of(roles));
                // String location = response.getHeaderString("Location");
                // String keycloakUserId = location.substring(
                // location.lastIndexOf("/") + 1);
                // User newUser = new User();
                // newUser.setFirstName(registrationRequestDTO.getFirstName());
                // newUser.setLastName(registrationRequestDTO.getLastName());
                // newUser.setDateOfBirth(registrationRequestDTO.getDateOfbirth());
                // newUser.setContactNo(registrationRequestDTO.getContactNo());
                // newUser.setKeycloakUserId(keycloakUserId);
                // newUser.setEmail(registrationRequestDTO.getEmail());
                // User saveResponse = userRepo.save(newUser);
                // if (saveResponse != null) {
                // return true;
                // }
                // }
                if (userRepo.findByEmail(registrationRequestDTO.getEmail()) != null) {
                        throw new DuplicateUserException("User Already Exist With this Credentials!");
                }
                User newUser = new User();
                newUser.setFirstName(registrationRequestDTO.getFirstName());
                newUser.setLastName(registrationRequestDTO.getLastName());
                newUser.setDateOfBirth(registrationRequestDTO.getDateOfbirth());
                newUser.setContactNo(registrationRequestDTO.getContactNo());
                newUser.setEmail(registrationRequestDTO.getEmail());
                newUser.setRole(UserRole.USER);
                User saveResponse = userRepo.save(newUser);
                if (saveResponse != null) {
                        userInterface.addUserDetails(saveResponse.getId());
                        return true;
                }
                return false;
        }

        // Login method
        public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO, HttpServletResponse response) {
                KeycloakTokenResponse tokenResponse = verifyViaKeycloak("login", "", loginRequestDTO);
                if (tokenResponse == null) {
                        throw new KeyCloakServerError("Something Error Occured in Keycloak!");
                }
                Claims claims = jwtUtil.extractClaims(
                                tokenResponse.getAccessToken());

                String keycloakUserId = claims.getSubject();

                User user = userRepo.findByKeycloakUserId(
                                keycloakUserId)
                                .orElseThrow();
                issueOrRemoveRefreshToken(response, tokenResponse.getRefreshToken(), 7 * 86400);
                return LoginResponseDTO.builder()
                                .accessToken(
                                                tokenResponse.getAccessToken())
                                .firstName(
                                                user.getFirstName())
                                .lastName(
                                                user.getLastName())
                                .id(user.getId())
                                .role(user.getRole())
                                .build();
        }

        // Refresh token rotation
        public LoginResponseDTO rotate(String refreshToken, HttpServletResponse response) {
                KeycloakTokenResponse tokenResponse = verifyViaKeycloak("refresh", refreshToken, null);
                if (tokenResponse == null) {
                        throw new KeyCloakServerError("Something Error Occured in Keycloak!");
                }
                issueOrRemoveRefreshToken(response, tokenResponse.getRefreshToken(), 0);
                Claims claims = jwtUtil.extractClaims(
                                tokenResponse.getAccessToken());
                String keycloakUserId = claims.getSubject();

                User user = userRepo.findByKeycloakUserId(
                                keycloakUserId)
                                .orElseThrow();
                if (user == null || !user.isAccountActive() || !user.isVerfied()) {
                        throw new UserNotFoundException("User Not Exist or Not Verified!");
                }
                return LoginResponseDTO.builder()
                                .accessToken(
                                                tokenResponse.getAccessToken())
                                .firstName(
                                                user.getFirstName())
                                .lastName(
                                                user.getLastName())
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

        // Verify User
        @PreAuthorize("hasRole('ADMIN')")
        public void verifyUser(VerifierDto verifierDto)
        {
                User user = userRepo.findById(verifierDto.getId()).orElseThrow();
                user.setVerfied(true);
                user.setKeycloakUserId(verifierDto.getKeycloakId());
                userRepo.save(user);
        }
}
