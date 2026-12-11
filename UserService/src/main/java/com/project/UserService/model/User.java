package com.project.UserService.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userName;

    private String employeeId;
    private String department;

    @Column(nullable = false)
    private String contactNo;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    private boolean isAccountActive = false;


}
