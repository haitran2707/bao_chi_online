package com.example.articleservice.service;

import com.example.articleservice.dto.ArticleDTO;
import com.example.articleservice.client.AuthorClient;
import com.example.articleservice.entity.Article;
import com.example.articleservice.entity.Category;
import com.example.articleservice.repository.ArticleRepository;
import com.example.articleservice.exception.AuthorNotFoundException;
import com.example.articleservice.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import feign.FeignException;

@Service
public class ArticleService {

    @Autowired
    private ArticleRepository repository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AuthorClient authorClient;

    // 🔹 Lấy tất cả article trong 1 category
    public List<ArticleDTO> getByCategory(Long categoryId) {
         return repository.findByCategoryId(categoryId)
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // 🔹 Lấy 1 article trong 1 category
    public ArticleDTO getByIdInCategory(Long categoryId, Long articleId) {
        Article entity = repository.findByIdAndCategoryId(articleId, categoryId)
                .orElseThrow(() -> new RuntimeException("Article not found in category " + categoryId));
        return toDTO(entity);
    }

    // 🔹 Tạo article trong 1 category
    public ArticleDTO create(Long categoryId, ArticleDTO dto) {
        validateAuthor(dto.getAuthorId());

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Article entity = toEntity(dto);
        entity.setCategory(category);

        return toDTO(repository.save(entity));
    }

    // 🔹 Cập nhật article trong 1 category
    public ArticleDTO update(Long categoryId, Long articleId, ArticleDTO dto) {
        validateAuthor(dto.getAuthorId());

        Article entity = repository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        if (entity.getCategory() == null || !entity.getCategory().getId().equals(categoryId)) {
            throw new RuntimeException("Article does not belong to category " + categoryId);
        }

        // 🔸 Lấy thông tin người dùng hiện tại
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) auth.getPrincipal();
        Long currentUserId = jwt.getClaim("userId");
        String role = jwt.getClaim("role");

        // 🔹 Phân quyền cập nhật:
        // AUTHOR & EXPERT → chỉ được sửa bài của chính mình
        // EDITOR & CHIEF_EDITOR → sửa bất kỳ bài nào
        if (role.equals("ROLE_AUTHOR") || role.equals("ROLE_EXPERT")) {
            if (!entity.getAuthorId().equals(currentUserId)) {
                throw new RuntimeException("Bạn chỉ được chỉnh sửa bài viết của chính mình.");
            }
        }

        entity.setTitle(dto.getTitle());
        entity.setSlug(dto.getSlug());
        entity.setThumbnail(dto.getThumbnail());
        entity.setArticleType(dto.getArticleType());
        entity.setPublishedAt(dto.getPublishedAt());
        entity.setStatus(dto.getStatus());
        entity.setViews(dto.getViews());
        entity.setUpdatedAt(LocalDateTime.now());

        // 🔹 Nếu status chuyển sang PUBLISHED mà trước đó chưa có publishedAt → set thời gian hiện tại
        if (dto.getStatus() == Article.Status.PUBLISHED && entity.getPublishedAt() == null) {
            entity.setPublishedAt(LocalDateTime.now());
        }

        // 🔹 Nếu status chuyển về DRAFT hoặc REVIEW → bỏ publishedAt (tùy quy tắc hệ thống)
        else if (dto.getStatus() != Article.Status.PUBLISHED) {
            entity.setPublishedAt(null);
        }

        return toDTO(repository.save(entity));
    }

    // 🔹 Xóa article trong 1 category
    public void delete(Long categoryId, Long articleId) {
        Article entity = repository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        if (entity.getCategory() == null || !entity.getCategory().getId().equals(categoryId)) {
            throw new RuntimeException("Article does not belong to category " + categoryId);
        }

        // 🔸 Lấy thông tin user hiện tại
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().iterator().next().getAuthority();

        // 🔹 Phân quyền xóa:
        // CHIEF_EDITOR → full quyền
        // EDITOR → chỉ xóa bài của AUTHOR hoặc EXPERT
        if (role.equals("ROLE_CHIEF_EDITOR")) {
            // full quyền — bỏ qua kiểm tra
        } else if (role.equals("ROLE_EDITOR")) {
            String authorRole = getAuthorRoleById(entity.getAuthorId());
            if (!("ROLE_AUTHOR".equals(authorRole) || "ROLE_EXPERT".equals(authorRole))) {
                throw new RuntimeException("EDITOR chỉ được xóa bài của AUTHOR hoặc EXPERT.");
            }
        } else {
            throw new RuntimeException("Bạn không có quyền xóa bài viết này.");
        }

        repository.delete(entity);
    }

    // 🔹 Kiểm tra Author tồn tại thông qua Author Service

    private void validateAuthor(Long authorId) {
        try {
            authorClient.getAuthorById(authorId);
        } catch (FeignException.NotFound ex) {
            throw new AuthorNotFoundException("Author with ID " + authorId + " not found");
        } catch (FeignException ex) {
            throw new RuntimeException("Error calling Author Service: " + ex.getMessage());
        }
    }

    // 🔹 Gọi sang Author Service để lấy role của tác giả
    private String getAuthorRoleById(Long authorId) {
        try {
            return authorClient.getAuthorById(authorId).getRole(); // Giả sử AuthorResponse có getRole()
        } catch (FeignException.NotFound ex) {
            throw new AuthorNotFoundException("Author with ID " + authorId + " not found");
        } catch (FeignException ex) {
            throw new RuntimeException("Error calling Author Service: " + ex.getMessage());
        }
    }

     // ==================== Mapping ====================
    private ArticleDTO toDTO(Article entity) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setSlug(entity.getSlug());
        dto.setThumbnail(entity.getThumbnail());
        dto.setArticleType(entity.getArticleType());
        dto.setPublishedAt(entity.getPublishedAt());
        dto.setStatus(entity.getStatus());
        dto.setAuthorId(entity.getAuthorId());
        dto.setCategoryId(entity.getCategory() != null ? entity.getCategory().getId() : null);
        dto.setViews(entity.getViews());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private Article toEntity(ArticleDTO dto) {
        Article entity = new Article();
        entity.setTitle(dto.getTitle());
        entity.setSlug(dto.getSlug());
        entity.setThumbnail(dto.getThumbnail());
        entity.setArticleType(dto.getArticleType());
        entity.setStatus(dto.getStatus());
        entity.setAuthorId(dto.getAuthorId());
        entity.setViews(dto.getViews());

        // Chỉ gán publishedAt nếu status là PUBLISHED
        if (dto.getStatus() == Article.Status.PUBLISHED) {
            entity.setPublishedAt(LocalDateTime.now());
        } else {
            entity.setPublishedAt(null);
        }

        return entity;
    }
}