package com.example.commentservice.service;

import com.example.commentservice.feign.ArticleClient;
import com.example.commentservice.feign.UserClient;
import com.example.commentservice.dto.CommentRequestDto;
import com.example.commentservice.dto.CommentResponseDto;
import com.example.commentservice.entity.Comment;
import com.example.commentservice.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ArticleClient articleClient;
    private final UserClient userClient;

    /**
     * Lấy userId từ JWT (email trong authentication) thông qua UserService
     */
    public Long resolveUserIdFromAuth(Authentication authentication) {
    String email = authentication.getName(); // từ claim "sub"
    String role = authentication.getAuthorities().iterator().next().getAuthority();

    // Nếu là Chief Editor thì không cần gọi sang UserService
    if ("ROLE_CHIEF_EDITOR".equals(role)) {
        // Có thể trả null hoặc 0 để logic deleteComment dùng riêng
        return null;
    }

    // Nếu là Reader thì mới gọi UserService để lấy userId thật
    return userClient.getUserIdByEmail(email);
}


    /**
     * Tạo comment mới
     */
    @Transactional
    public CommentResponseDto createComment(CommentRequestDto dto) {
        if (!articleClient.existsById(dto.getCategoryId(),dto.getArticleId())) {
            throw new RuntimeException("Article khong ton tai");
        }

        if (!userClient.isReader(dto.getUserId())) {
            throw new RuntimeException("User khong phai reader");
        }

        Comment comment = Comment.builder()
                .articleId(dto.getArticleId())
                .userId(dto.getUserId())
                .content(dto.getContent())
                .parentId(dto.getParentId())
                .status(Comment.Status.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return mapToResponse(commentRepository.save(comment));
    }

    /**
     * Lấy comment theo ID
     */
    public CommentResponseDto getComment(Long id) {
        return commentRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Comment khong ton tai"));
    }

    /**
     * Lấy tất cả comment theo bài viết
     */
    public List<CommentResponseDto> getCommentsByArticle(Long articleId) {
        return commentRepository.findByArticleId(articleId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Cập nhật comment 
     */
    @Transactional
    public CommentResponseDto updateComment(Long id, CommentRequestDto dto) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment khong ton tai"));

        if (!comment.getUserId().equals(dto.getUserId())) {
            throw new RuntimeException("Khong the cap nhat comment cua nguoi khac");
        }

        comment.setContent(dto.getContent());
        comment.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(commentRepository.save(comment));
    }

    /**
     * Xóa comment 
     */
    @Transactional
    public void deleteComment(Long id, Long userId, String role) {
    Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Comment khong ton tai"));

    switch (role) {
        case "ROLE_CHIEF_EDITOR":
            //  Có thể xóa bất kỳ comment nào         
            commentRepository.delete(comment);
            break;

        case "ROLE_READER":
            //  Chỉ được xóa comment của chính mình
            if (!comment.getUserId().equals(userId)) {
                throw new RuntimeException("Ban khong the xoa comment cua nguoi khac");
            }
            commentRepository.delete(comment);
            break;

        default:
            throw new RuntimeException("Vai tro khong hop le");
        }
    }

    /**
     * Map Entity -> Response DTO
     */
    private CommentResponseDto mapToResponse(Comment comment) {
        return CommentResponseDto.builder()
                .id(comment.getId())
                .articleId(comment.getArticleId())
                .userId(comment.getUserId())
                .content(comment.getContent())
                .parentId(comment.getParentId())
                .status(comment.getStatus().name())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}