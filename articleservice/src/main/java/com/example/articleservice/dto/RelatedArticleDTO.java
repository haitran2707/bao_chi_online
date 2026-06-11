package com.example.articleservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RelatedArticleDTO {
    private Long articleId;
    private Long relatedArticleId;
    private LocalDateTime createdAt;
}