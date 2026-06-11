package com.example.authorservice.dto;
import lombok.Data;
// DTO dùng khi client gửi dữ liệu để tạo hoặc cập nhật Author
@Data
public class AuthorRequestDTO {
    private Long userId; // ID từ UserService
    private String fullName;
    private String address;
    private String email;
    private String bio;
    private String phone;
}