package com.example.qsybooks.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
@Entity
@Data
@Table(name="users", indexes = {
    @Index(name="idx_username", columnList = "username"),
    @Index(name="idx_email", columnList = "email"),
    @Index(name="idx_is_active", columnList = "isActive"),
    @Index(name="idx_location", columnList = "location")
})
public class User {

    //Core fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    private String password;

    @Column(unique = true)
    private String email;

    private String nickname;

    private String avatarUrl;

    private String bio;

    //Status fields
    @Column(name="registration_date", nullable=false)
    private LocalDateTime registrationDate;

    @Column(name="last_login")
    private LocalDateTime lastLogin;

    private boolean isActive;

    //information fields
    private String gender;
    private String location;


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Post> posts;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;
}
