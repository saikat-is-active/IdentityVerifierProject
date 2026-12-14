package com.project.AdminService.client;

import com.project.AdminService.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "UserService",
        url = "${user.service.url}"
)
public interface UserServiceClient {

    @GetMapping("/get/{userId}")
    UserResponseDto getUser(@PathVariable("userId") Long userId);

    @PutMapping("/update/user")
    void updateUser(
            @RequestParam("userId") Long userId,
            @RequestParam("employeeId") String employeeId,
            @RequestParam("department") String department,
            @RequestParam("keycloakUserId") String keycloakUserId
    );
}