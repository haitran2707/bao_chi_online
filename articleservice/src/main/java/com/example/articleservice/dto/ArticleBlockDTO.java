package com.example.articleservice.dto;

import com.example.articleservice.entity.ArticleBlock;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleBlockDTO {
    private Long id;
    private Long articleId;
    private ArticleBlock.BlockType type;
    private String content;
    private Long mediaId;
    private String metadata;
    private Integer position;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}