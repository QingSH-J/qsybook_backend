package com.example.qsybooks.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.qsybooks.dto.UserResponseDto;
import com.example.qsybooks.entity.User;
import com.example.qsybooks.service.UserService;
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }
            UserResponseDto responseDto = new UserResponseDto();
            responseDto.setUsername(user.getUsername());
            responseDto.setEmail(user.getEmail());
            responseDto.setFullName(user.getNickname());
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
}
