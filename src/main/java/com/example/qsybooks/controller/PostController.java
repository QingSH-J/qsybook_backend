package com.example.qsybooks.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.qsybooks.dto.PostPostDto;
import com.example.qsybooks.entity.Post;
import com.example.qsybooks.service.PostService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    
    @Autowired
    private PostService postService;

    @GetMapping("")
    public List<PostPostDto> getAllPosts(){
        return postService.getAllPosts();
    }
}
