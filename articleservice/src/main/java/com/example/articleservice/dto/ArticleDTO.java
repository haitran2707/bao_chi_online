package com.example.articleservice.dto;

import com.example.articleservice.entity.Article;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleDTO {
    private Long id;
    private String title;
    private String slug;
    private String thumbnail;
    private Article.ArticleType articleType;
    private LocalDateTime publishedAt;
    private Article.Status status;
    private Long authorId;
    private Long categoryId;
    private Integer views;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}