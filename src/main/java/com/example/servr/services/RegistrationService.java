package com.example.servr.services;

import com.example.servr.models.User;
import com.example.servr.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegistrationService(UserRepository userRepository,
                               PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User prepare(User user, String role) {
        if (user == null || isEmpty(user.getUsername()) || isEmpty(user.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and password are required");

        user.setUsername(user.getUsername().trim());

        if (user.getPassword().length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters");

        if (userRepository.existsByUsername(user.getUsername()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username '" + user.getUsername() + "' is already taken");

        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(role);
        return user;
    }

    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
    }

    public boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
