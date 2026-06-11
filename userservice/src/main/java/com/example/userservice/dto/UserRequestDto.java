package com.example.userservice.dto;

import com.example.userservice.entity.User.Role;
import com.example.userservice.entity.User.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequestDto {
    @Size(min = 3, max = 100, message = "Tên người dùng phải từ 3 đến 100 ký tự")
    private String username;

    @Size(max = 255, message = "Mật khẩu tối đa 255 ký tự")
    private String password; // Chỉ dùng cho local auth

    @Email(message = "Email không hợp lệ")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    private String email;

    @Size(max = 150, message = "Họ tên tối đa 150 ký tự")
    private String fullName;

    private String avatar;

    private Role role; // Admin gán role, client mặc định READER
    private Status status; // Chỉ admin có thể thay đổi
}