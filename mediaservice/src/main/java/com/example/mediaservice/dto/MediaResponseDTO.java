package com.example.mediaservice.dto;

import com.example.mediaservice.entity.Media;
import lombok.Data;

import java.time.LocalDateTime;

// Dùng để trả dữ liệu media cho client
@Data
public class MediaResponseDTO {
    private Long id;
    private String title;
    private Media.MediaType type;
    private String url;
    private String description;
    private Long uploadedBy;
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;
}