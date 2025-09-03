package com.example.qsybooks.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.qsybooks.entity.Post;
public interface PostRepo extends JpaRepository<Post, Long> {

    List<Post> findByUserId(Long id);
}
