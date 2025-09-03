package com.example.qsybooks.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;
import com.example.qsybooks.repo.PostRepo;
import com.example.qsybooks.entity.Post;
import com.example.qsybooks.annotation.*;
import jakarta.transaction.Transactional;
import com.example.qsybooks.dto.PostPostDto;
@Service
public class PostService {
    
    @Autowired
    private PostRepo postRepo;
    
    @Transactional
    public Post createPost(Post post) {
        post.setCreatedAt(java.time.LocalDateTime.now());
        Post newPost = postRepo.save(post);
        return newPost;
    }

    @ReadOnly
    public List<Post> getPostsByUserId(Long userId){
        return postRepo.findByUserId(userId);
    }

    @ReadOnly
    public List<PostPostDto> getAllPosts(){
        List<Post> posts = postRepo.findAll();
        return posts.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public PostPostDto convertToDto(Post post) {
        PostPostDto dto = new PostPostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setCreatedAt(post.getCreatedAt());
        return dto;
    }

    
}
