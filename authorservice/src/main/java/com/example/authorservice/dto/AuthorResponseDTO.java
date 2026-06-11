package com.example.authorservice.dto;

import lombok.Data;

// DTO dùng để trả dữ liệu Author về cho client
@Data
public class AuthorResponseDTO {
    private Long id;
    private String fullName;
    private String address;
    private String email;
    private String bio;
    private String phone;
}