package com.project.AdminService.serviceImpl;

import com.project.AdminService.client.UserServiceClient;
import com.project.AdminService.dto.UserResponseDto;
import com.project.AdminService.model.UserEntries;
import com.project.AdminService.repo.UserEntriesRepo;
import com.project.AdminService.service.AdminService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {
    private final UserEntriesRepo userEntriesRepo;
    private final UserServiceClient userServiceClient;

    public AdminServiceImpl(UserEntriesRepo userEntriesRepo,UserServiceClient userServiceClient){
        this.userEntriesRepo = userEntriesRepo;
        this.userServiceClient = userServiceClient;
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
        if(admin == null) throw new RuntimeException("User not found with this id: "+admin);
        if(!admin.getRole().equalsIgnoreCase("admin")){
            throw new RuntimeException("Access denied as user is not an admin");
        }

        List<UserEntries> list = userEntriesRepo.findAll();

        List<UserResponseDto> responseDtos = new ArrayList<>();

        for(UserEntries ue : list){
            UserResponseDto responseDto = userServiceClient.getUser(ue.getUserId());
            if(responseDto != null) responseDtos.add(responseDto);
        }

        return responseDtos;
    }

    @Override
    public UserResponseDto approveRequestByUserId(Long userId, String department) {
        return null;
    }
}
