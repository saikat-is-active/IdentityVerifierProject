package com.project.UserService.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "ADMINSERVICE")
public interface UserInterface {
    @PostMapping("/add/user/{userId}")
    public void addUserDetails(@PathVariable("userId") Long userId);
}
