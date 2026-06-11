package com.example.userservice.dto;

import com.example.userservice.entity.User.Provider;
import com.example.userservice.entity.User.Role;
import com.example.userservice.entity.User.Status;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponseDto {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String avatar;
    private Provider provider;
    private String externalId;
    private Role role;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}