package com.example.commentservice.dto;

import lombok.Data;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
@Data
public class CommentResponseDto {
    private Long id;
    private Long articleId;
    private Long userId;
    private String content;
    private Long parentId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}