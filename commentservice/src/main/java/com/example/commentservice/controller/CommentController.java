package com.example.commentservice.controller;

import com.example.commentservice.dto.CommentRequestDto;
import com.example.commentservice.dto.CommentResponseDto;
import com.example.commentservice.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // Tạo comment - chỉ reader mới được
    @PostMapping
    @PreAuthorize("hasRole('READER')")
    public CommentResponseDto createComment(@Valid @RequestBody CommentRequestDto dto,
                                            Authentication authentication) {
        // Lấy userId từ JWT (hoặc email nếu JWT lưu email)
        Long userId = commentService.resolveUserIdFromAuth(authentication);
        dto.setUserId(userId);
        return commentService.createComment(dto);
    }

    // Lấy comment theo ID 
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public CommentResponseDto getComment(@PathVariable Long id) {
        return commentService.getComment(id);
    }

    // Lấy comment theo bài viết 
    @GetMapping("/article/{articleId}/comments")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public List<CommentResponseDto> getCommentsByArticle(@PathVariable Long articleId) {
        return commentService.getCommentsByArticle(articleId);
    }

    // Cập nhật comment - chỉ reader mới được, chỉ comment của chính user
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('READER')")
    public CommentResponseDto updateComment(@PathVariable Long id,
                                            @Valid @RequestBody CommentRequestDto dto,
                                            Authentication authentication) {
        Long userId = commentService.resolveUserIdFromAuth(authentication);
        dto.setUserId(userId);

        return commentService.updateComment(id, dto);
    }

    // Xóa comment - chỉ reader, chief_editor mới được, chỉ comment của chính user
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('READER','CHIEF_EDITOR')")
    public void deleteComment(@PathVariable Long id, Authentication authentication) {
        Long userId = commentService.resolveUserIdFromAuth(authentication);
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        commentService.deleteComment(id, userId, role);
    }
}