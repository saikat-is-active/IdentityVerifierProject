package com.project.AdminService.repo;

import com.project.AdminService.model.UserEntries;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserEntriesRepo extends JpaRepository<UserEntries,Long>{
}
