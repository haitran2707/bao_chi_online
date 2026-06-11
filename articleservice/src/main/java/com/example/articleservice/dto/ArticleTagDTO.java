package com.example.articleservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleTagDTO {
    private Long articleId;
    private Long tagId;
    private LocalDateTime createdAt;
}