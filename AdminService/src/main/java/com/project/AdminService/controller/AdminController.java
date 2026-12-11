package com.project.AdminService.controller;

import com.project.AdminService.dto.UserResponseDto;
import com.project.AdminService.enums.Department;
import com.project.AdminService.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;
    public AdminController(AdminService adminService){
        this.adminService = adminService;
    }


    @GetMapping("/get/{userId}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long userId){
        UserResponseDto dto = adminService.getUserById(userId);
        return ResponseEntity.ok().body(dto);
    }

    @GetMapping("/get/requests/{userId}")
    public ResponseEntity<List<UserResponseDto>> getUserRequests(@PathVariable Long userId){
        List<UserResponseDto> res = adminService.getAllRequestEntries(userId);
        return ResponseEntity.ok().body(res);
    }

    @PostMapping("/approve/request/{userId}/{department}")
    public ResponseEntity<UserResponseDto> approveRequest(
            @PathVariable Long userId,
            @PathVariable String department
    ){
        UserResponseDto dto = adminService.approveRequestByUserId(userId,department);
        return ResponseEntity.ok().body(dto);
    }
}
