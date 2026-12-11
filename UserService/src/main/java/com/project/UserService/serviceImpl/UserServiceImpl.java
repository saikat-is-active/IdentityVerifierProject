package com.project.UserService.serviceImpl;

import java.util.List;

import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestClient;

import com.project.UserService.dto.KeycloakTokenResponse;
import com.project.UserService.dto.LoginRequestDTO;
import com.project.UserService.dto.LoginResponseDTO;
import com.project.UserService.dto.RegistrationRequestDTO;
import com.project.UserService.enums.UserRole;
import com.project.UserService.model.User;
import com.project.UserService.repositories.UserRepo;
import com.project.UserService.service.UserService;
import com.project.UserService.utils.JwtUtil;

import io.jsonwebtoken.Claims;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final Keycloak keycloak;
    private final RestClient restClient;
    private final JwtUtil jwtUtil;
    @Value("${keycloak.realm}")
    private String realmName;
    @Value("${keycloak.client-secret}")
    private String clientSecret;

    public boolean registerNewUser(RegistrationRequestDTO registrationRequestDTO) {
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setEnabled(true);
        userRepresentation.setEmail(registrationRequestDTO.getEmail());
        userRepresentation.setUsername(registrationRequestDTO.getEmail());
        userRepresentation.setFirstName(registrationRequestDTO.getFirstName());
        userRepresentation.setLastName(registrationRequestDTO.getLastName());
        System.out.println(-1);
        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setType(CredentialRepresentation.PASSWORD);
        credentials.setValue(registrationRequestDTO.getPassword());
        credentials.setTemporary(false);
        userRepresentation.setCredentials(List.of(credentials));
        System.out.println(0);

        Response response = keycloak
                .realm(realmName)
                .users()
                .create(userRepresentation);
        if (response.getStatus() == 201) {
            String userId = CreatedResponseUtil.getCreatedId(response);
            RoleRepresentation roles = keycloak
                    .realm(realmName)
                    .roles()
                    .get(UserRole.USER.toString())
                    .toRepresentation();
            keycloak
                    .realm(realmName)
                    .users()
                    .get(userId)
                    .roles()
                    .realmLevel()
                    .add(List.of(roles));
            String location = response.getHeaderString("Location");
            String keycloakUserId = location.substring(
                    location.lastIndexOf("/") + 1);
            User newUser = new User();
            newUser.setFirstName(registrationRequestDTO.getFirstName());
            newUser.setLastName(registrationRequestDTO.getLastName());
            newUser.setDateOfBirth(registrationRequestDTO.getDateOfbirth());
            newUser.setContactNo(registrationRequestDTO.getContactNo());
            newUser.setKeycloakUserId(keycloakUserId);
            newUser.setEmail(registrationRequestDTO.getEmail());
            User saveResponse = userRepo.save(newUser);
            if (saveResponse != null) {
                return true;
            }
        }
        return false;
    }

    public LoginResponseDTO loginUser(LoginRequestDTO loginRequestDTO) {
        System.out.println("Login Service Invoked!");
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "admin_1234");
        form.add("client_id", "user-app");
        form.add("client_secret", clientSecret);

        form.add("username",
                loginRequestDTO.getEmail());

        form.add("password",
                loginRequestDTO.getPassword());
        System.out.println("Map settled.");
        KeycloakTokenResponse tokenResponse = restClient.post()
                .uri(
                        "http://localhost:8080/realms/user-service/protocol/openid-connect/token")
                .contentType(
                        MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(
                        KeycloakTokenResponse.class);
        System.out.println("Got Response of Token!");
        Claims claims = jwtUtil.extractClaims(
                tokenResponse.getAccessToken());
        System.out.println("Got the Claim!");

        String keycloakUserId = claims.getSubject();
        System.out.println("keycloakId:"+keycloakUserId);

        User user = userRepo.findByKeycloakUserId(
                keycloakUserId)
                .orElseThrow();

        return LoginResponseDTO.builder()
                .accessToken(
                        tokenResponse.getAccessToken())
                .refreshToken(
                        tokenResponse.getRefreshToken())
                .firstName(
                        user.getFirstName())
                .lastName(
                        user.getLastName())
                .build();
    }
}
