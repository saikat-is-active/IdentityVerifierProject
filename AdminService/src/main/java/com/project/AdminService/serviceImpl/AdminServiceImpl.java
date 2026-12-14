package com.project.AdminService.serviceImpl;

import com.project.AdminService.client.UserServiceClient;
import com.project.AdminService.dto.UserResponseDto;
import com.project.AdminService.model.UserEntries;
import com.project.AdminService.repo.UserEntriesRepo;
import com.project.AdminService.service.AdminService;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.stereotype.Service;
import jakarta.ws.rs.core.Response;
import org.keycloak.representations.idm.UserRepresentation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {
    private final UserEntriesRepo userEntriesRepo;
    private final UserServiceClient userServiceClient;
    private final Keycloak keycloak;

    public AdminServiceImpl(
            UserEntriesRepo userEntriesRepo,
            UserServiceClient userServiceClient,
            Keycloak keycloak
    ) {
        this.userEntriesRepo = userEntriesRepo;
        this.userServiceClient = userServiceClient;
        this.keycloak = keycloak;
    }


    @Override
    public void addUserDetails(Long userId) {
        UserResponseDto dto = userServiceClient.getUser(userId);
        if(dto == null) throw new RuntimeException("User not found with this id");

        UserEntries entry = new UserEntries();

        entry.setUserId(dto.getUserId());
        entry.setRequestedAt(LocalDateTime.now());

        userEntriesRepo.save(entry);
    }

    @Override
    public UserResponseDto getUserById(Long userId) {
        return userServiceClient.getUser(userId);
    }

    @Override
    public List<UserResponseDto> getAllRequestEntries(Long userId) {

        UserResponseDto admin = userServiceClient.getUser(userId);

        if (admin == null) {
            throw new RuntimeException(
                    "User not found with this id: " + userId
            );
        }

        if (admin.getRole() == null ||
                !admin.getRole().equalsIgnoreCase("ADMIN")) {
            throw new RuntimeException(
                    "Access denied as user is not an admin"
            );
        }

        List<UserEntries> list = userEntriesRepo.findAll();
        List<UserResponseDto> responseDtos = new ArrayList<>();

        for (UserEntries entry : list) {
            UserResponseDto dto =
                    userServiceClient.getUser(entry.getUserId());

            if (dto != null) {
                responseDtos.add(dto);
            }
        }

        return responseDtos;
    }

    @Override
    public UserResponseDto approveRequestByUserId(Long userId, String department) {

        // 1. Fetch user details from UserService
        UserResponseDto user = userServiceClient.getUser(userId);

        if (user == null) {
            throw new RuntimeException("User not found: " + userId);
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new RuntimeException("User email is missing");
        }

        // 2. Generate employee ID
        String employeeId = generateEmployeeId(
                user.getName(),
                user.getEmail(),
                department
        );

        // 3. Create user in Keycloak
        String keycloakUserId = createKeycloakUser(user);

        // 4. Assign USER role
        assignUserRole(keycloakUserId);

        // 5. Update employee details in UserService
        userServiceClient.updateUser(
                userId,
                employeeId,
                department,
                keycloakUserId
        );

        // 6. Send activation email
        sendActivationEmail(keycloakUserId);

        return user;
    }
    private String generateEmployeeId(String name, String email, String department) {

        String deptCode = department
                .replaceAll("[^a-zA-Z]", "")
                .toUpperCase();

        String nameCode = name
                .replaceAll("[^a-zA-Z]", "")
                .toUpperCase();

        nameCode = nameCode.substring(0, Math.min(3, nameCode.length()));

        int randomNumber = (int) (Math.random() * 9000) + 1000;

        return deptCode + "-" + nameCode + "-" + randomNumber;
    }
    private void sendActivationEmail(String keycloakUserId) {

        keycloak
                .realm("StaffManagement")
                .users()
                .get(keycloakUserId)
                .executeActionsEmail(
                        List.of("VERIFY_EMAIL", "UPDATE_PASSWORD")
                );
    }
    private void assignUserRole(String keycloakUserId) {

        RoleRepresentation userRole = keycloak
                .realm("StaffManagement")
                .roles()
                .get("USER")
                .toRepresentation();

        keycloak
                .realm("StaffManagement")
                .users()
                .get(keycloakUserId)
                .roles()
                .realmLevel()
                .add(List.of(userRole));
    }
    private String createKeycloakUser(UserResponseDto user) {

        UserRepresentation userRepresentation =
                new UserRepresentation();

        userRepresentation.setUsername(user.getEmail());
        userRepresentation.setEmail(user.getEmail());
        userRepresentation.setFirstName(user.getName());

        userRepresentation.setEnabled(true);
        userRepresentation.setEmailVerified(false);

        userRepresentation.setRequiredActions(
                List.of("VERIFY_EMAIL", "UPDATE_PASSWORD")
        );

        try (Response response = keycloak
                .realm("StaffManagement")
                .users()
                .create(userRepresentation)) {

            if (response.getStatus() != 201) {
                throw new RuntimeException(
                        "Keycloak user creation failed. Status: "
                                + response.getStatus()
                );
            }

            String location = response.getHeaderString("Location");

            return location.substring(location.lastIndexOf('/') + 1);
        }
    }
}
