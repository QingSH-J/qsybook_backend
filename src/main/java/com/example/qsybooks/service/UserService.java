package com.example.qsybooks.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.qsybooks.entity.User;
import com.example.qsybooks.repo.UserRepo;
@Service
public class UserService implements UserDetailsService {
    
    @Autowired
    private UserRepo userRepo;

    //Add user related logic here
    public User register(User user){
        User existingUser = userRepo.findByUsername(user.getUsername());
        if (existingUser != null){
            throw new IllegalArgumentException("Username already exists");
        }

        //hash password before saving
        String hashedPassword = new BCryptPasswordEncoder().encode(user.getPassword());
        
        User newUser = new User();
        newUser.setUsername(user.getUsername());
        newUser.setPassword(hashedPassword);
        newUser.setEmail(user.getEmail());
        newUser.setNickname(user.getNickname());
        newUser.setAvatarUrl(user.getAvatarUrl());
        newUser.setBio(user.getBio());  
        newUser.setGender(user.getGender());
        newUser.setLocation(user.getLocation());
        newUser.setActive(true); //default active status
        newUser.setRegistrationDate(java.time.LocalDate.now().toString());
        newUser.setLastLogin(java.time.LocalDate.now().toString()); 

        return userRepo.save(newUser);
    }

    public String login(String email, String password){

        User existingUser = userRepo.findByEmail(email);
        
        if (existingUser == null){
            throw new IllegalArgumentException("The email is not registered");
        }

        //check password

        if (!new BCryptPasswordEncoder().matches(password, existingUser.getPassword())){
            throw new IllegalArgumentException("Incorrect password");
        }

        //update last login time
        existingUser.setLastLogin(java.time.LocalDate.now().toString());
        userRepo.save(existingUser);

        //generate a token for the user
        UserDetails userDetails = org.springframework.security.core.userdetails.User.withUsername(existingUser.getUsername())
                .password(existingUser.getPassword())
                .authorities("USER") //default role
                .build();
        return new JwtService().generateToken(userDetails);
    }

    @Override
    public UserDetails loadUserByUsername(String username){
        User user = userRepo.findByUsername(username);
        if (user == null) {
            user = userRepo.findByEmail(username);
        }

        if (user == null){
            throw new UsernameNotFoundException("User not found: " + username);
        }
        
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("USER") //default role
                .build();
    }

    
}
