package com.example.qsybooks.repo;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.qsybooks.entity.User;


@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    @Cacheable(value="userByUsername", key="#username")
    User findByUsername(String username);
    @Cacheable(value="userByEmail", key="#email")
    User findByEmail(String email);
    List<User> findByIsActive(boolean isActive);
    List<User> findByLocation(String location);
}