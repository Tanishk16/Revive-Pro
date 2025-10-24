package com.example.RevivePro.RevivePro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


// This is the DTO file (Data transfer object)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationRequest {
    private String username;
    private String password;
    private String email;
    private String role; // Eg: User, Hospital_Admin
}
