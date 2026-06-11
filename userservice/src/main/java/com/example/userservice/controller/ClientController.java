package com.example.userservice.controller;

import com.example.userservice.dto.UserRequestDto;
import com.example.userservice.dto.UserResponseDto;
import com.example.userservice.entity.User.Role;
import com.example.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/client/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('READER')")
public class ClientController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponseDto getCurrentUser(Authentication authentication) {
        // Sau khi JWT filter xác thực -> username = email
        String email = authentication.getName();
        return userService.getUserByEmail(email);
    }

    @PutMapping("/me")
    public UserResponseDto updateCurrentUser(Authentication authentication,
                                             @Valid @RequestBody UserRequestDto dto) {
        String email = authentication.getName();

        // Lấy userId từ DB bằng email
        Long userId = userService.getUserByEmail(email).getId();

        return userService.updateUser(userId, dto, false);
    }

    //  Dùng cho CommentService gọi qua Feign
    @GetMapping("/email/{email}/id")
    public Long getUserIdByEmail(@PathVariable String email) {
        return userService.getUserByEmail(email).getId();
    }

    //  Kiểm tra user có role READER
    @GetMapping("/{userId}/isReader")
    public Boolean isReader(@PathVariable Long userId) {
        UserResponseDto user = userService.getUserById(userId);
        return user.getRole() == Role.READER;
    }
}