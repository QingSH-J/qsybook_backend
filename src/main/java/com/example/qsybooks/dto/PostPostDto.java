package com.example.qsybooks.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PostPostDto {
    private Long id;
    private String title;
    private String authorname;
    private LocalDateTime createdAt;
}
