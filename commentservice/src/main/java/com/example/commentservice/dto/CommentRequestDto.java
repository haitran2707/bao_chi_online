package com.example.commentservice.dto;

import lombok.Data;

@Data
public class CommentRequestDto {
    private Long articleId;
    private Long categoryId;
    private String content;
    private Long parentId;  // Optional for replies
    private Long userId;
}