package com.project.UserService.repositories;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.UserService.model.User;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {
    Optional<User> findByKeycloakUserId(String userId);

    Object findByEmail(String email);
}
