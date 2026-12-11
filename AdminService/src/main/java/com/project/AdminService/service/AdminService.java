package com.project.AdminService.service;


import com.project.AdminService.dto.UserResponseDto;
import com.project.AdminService.model.UserEntries;

import java.util.List;

public interface AdminService {
    void addUserDetails(Long Id);

    UserResponseDto getUserById(Long userId);
    List<UserResponseDto> getAllRequestEntries(Long userId);
    UserResponseDto approveRequestByUserId(Long userId,String department);
}
