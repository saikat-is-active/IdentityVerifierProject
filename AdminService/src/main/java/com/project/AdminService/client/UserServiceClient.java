package com.project.AdminService.client;


import com.project.AdminService.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "UserService",
        url = "${user.service.url}"
)
public interface UserServiceClient {

    @GetMapping("/get/{userId}")
    UserResponseDto getUser(@PathVariable Long userId);
}
