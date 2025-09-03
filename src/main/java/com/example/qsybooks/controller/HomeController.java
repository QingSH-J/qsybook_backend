package com.example.qsybooks.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.qsybooks.dto.UserLoginDto;
import com.example.qsybooks.dto.UserRegistrationDto;
import com.example.qsybooks.dto.UserResponseDto;
import com.example.qsybooks.entity.User;
import com.example.qsybooks.service.UserService;
@RestController
@RequestMapping("/api")
public class HomeController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String getMethodName() {
        return "Welcome to QsyBooks!";
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> registerUser(@RequestBody UserRegistrationDto registrationDto) {
        try {
            User user = new User();
            user.setUsername(registrationDto.getUsername());
            user.setPassword(registrationDto.getPassword());
            user.setEmail(registrationDto.getEmail());
            user.setNickname(registrationDto.getNickname());
            // Set other fields as needed

            User registeredUser = userService.register(user);

            UserResponseDto responseDto = new UserResponseDto();
            responseDto.setUsername(registeredUser.getUsername());
            responseDto.setEmail(registeredUser.getEmail());
            responseDto.setFullName(registeredUser.getNickname()); // Assuming nickname is full name

            return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody UserLoginDto loginDto) {
    try {
        String token = userService.login(loginDto.getEmail(), loginDto.getPassword());
        String username = userService.findByEmail(loginDto.getEmail()).getUsername();
        String email = userService.findByEmail(loginDto.getEmail()).getEmail();
        // Create response with token
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("username", username);
        response.put("email", email);
        response.put("tokenType", "Bearer");
        response.put("message", "Login successful");
        
        return ResponseEntity.ok(response);
        
    } catch (IllegalArgumentException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        
    } catch (Exception e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Login failed");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
}
