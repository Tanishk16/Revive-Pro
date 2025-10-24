package com.example.RevivePro.RevivePro.service;

import com.example.RevivePro.RevivePro.Repository.UserRepository;
import com.example.RevivePro.RevivePro.dto.UserRegistrationRequest;
import com.example.RevivePro.RevivePro.model.Users;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // This is call dependency injection
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // register new user
    @Transactional
    public Users registerNewUser(UserRegistrationRequest request) {
        // FIX: Use getUsername() instead of getName()
        logger.info("Attempting to register the new user: {}", request.getUsername());

        // check if username already exists
        // FIX: Use getUsername()
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            logger.warn("User registration failed: Username '{}' already exists.", request.getUsername());
            throw new RuntimeException("Username already exists");
        }

        // check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            logger.warn("User registration failed: Email '{}' already exists.", request.getEmail());
            throw new RuntimeException("Email already exists");
        }

        // create a new user entity from the DTO
        Users user = new Users();

        // FIX: Use getUsername()
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole(request.getRole() != null && !request.getRole().isEmpty() ? request.getRole() : "ROLE_USER");

        Users savedUser = userRepository.save(user);
        logger.info("User '{}' registered successfully with ID: {}", savedUser.getUsername(), savedUser.getId());
        return savedUser;
    }

    public Optional<Users> findByUserName(String username){
        return userRepository.findByUsername(username);
    }

    public Optional<Users> findById(Long id){
        return userRepository.findById(id);
    }

}
