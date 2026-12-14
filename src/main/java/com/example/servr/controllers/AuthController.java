package com.example.servr.controllers;

import com.example.servr.dto.AuthenticationDTO;
import com.example.servr.dto.RegistrationDTO;
import com.example.servr.models.Student;
import com.example.servr.models.User;
import com.example.servr.repositories.UserRepository;
import com.example.servr.security.JWTUtil;
import com.example.servr.services.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentService studentService;

    @PostMapping("/login")
    public Map<String, String> performLogin(@RequestBody AuthenticationDTO authenticationDTO) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(authenticationDTO.getUsername(),
                        authenticationDTO.getPassword());

        try {
            authenticationManager.authenticate(authenticationToken);
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect username or password");
        }

        User user = userRepository.findByUsername(authenticationDTO.getUsername()).get();
        return authResponse(user);
    }

    @PostMapping("/register")
    public Map<String, String> performRegistration(@RequestBody RegistrationDTO dto) {
        Student student = studentService.register(dto);
        return authResponse(student.getUser());
    }

    //todo dto
    private Map<String, String> authResponse(User user) {
        String token = jwtUtil.generateToken(user.getUsername());
        return Map.of("jwt-token", token, "role", user.getRole(), "username", user.getUsername());
    }
}
