package com.example.mediaservice.dto;

import com.example.mediaservice.entity.Media;
import lombok.Data;

// Dùng để client gửi dữ liệu khi tạo/cập nhật media
@Data
public class MediaRequestDTO {
    private String title;
    private Media.MediaType type;
    private String url;
    private String description;
    private Long uploadedBy; // ID của người dùng upload media
}
