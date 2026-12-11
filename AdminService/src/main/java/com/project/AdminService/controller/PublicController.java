package com.project.AdminService.controller;

import com.project.AdminService.service.AdminService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
public class PublicController {
    private final AdminService adminService;
    public PublicController(AdminService adminService){
        this.adminService = adminService;
    }


    @PostMapping("/add/user/{userId}")
    public void addUserDetails(@PathVariable Long userId){
        adminService.addUserDetails(userId);
    }
}
