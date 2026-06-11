package com.example.articleservice.controller;

import com.example.articleservice.dto.ArticleDTO;
import com.example.articleservice.exception.AuthorNotFoundException;
import com.example.articleservice.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories/{categoryId}/articles")
public class ArticleController {

    @Autowired
    private ArticleService service;

    // 🔹 Lấy tất cả article trong 1 category, ai cũng xem được
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<ArticleDTO> getAllByCategory(@PathVariable Long categoryId) {
        return service.getByCategory(categoryId);
    }

    // 🔹 Lấy chi tiết 1 article trong category, ai cũng xem được
    @GetMapping("/{articleId}")
    @PreAuthorize("permitAll()")
    public ArticleDTO getById(@PathVariable Long categoryId, @PathVariable Long articleId) {
        return service.getByIdInCategory(categoryId, articleId);
    }

    // 🔹 Tạo article mới trong category
    @PostMapping
    @PreAuthorize("hasAnyRole('EXPERT','EDITOR','CHIEF_EDITOR')")
    public ArticleDTO create(@PathVariable Long categoryId, @RequestBody ArticleDTO dto) {
        return service.create(categoryId, dto);
    }

    // 🔹 Cập nhật article trong category
    //  EXPERT chỉ được sửa bài của chính mình
    // EDITOR và CHIEF_EDITOR được sửa tất cả bài
    @PutMapping("/{articleId}")
    @PreAuthorize("hasAnyRole('EXPERT','EDITOR','CHIEF_EDITOR')")
    public ArticleDTO update(@PathVariable Long categoryId, @PathVariable Long articleId, @RequestBody ArticleDTO dto) {
        return service.update(categoryId, articleId, dto);
    }

    // 🔹 Xóa article trong category
    // CHIEF_EDITOR: full quyền xóa
    // EDITOR: chỉ xóa bài của AUTHOR hoặc EXPERT
    @DeleteMapping("/{articleId}")
    @PreAuthorize("hasAnyRole('EDITOR','CHIEF_EDITOR')")
    public ResponseEntity<Void> delete(@PathVariable Long categoryId, @PathVariable Long articleId) {
        service.delete(categoryId, articleId);
        return ResponseEntity.noContent().build();
    }

    // 🔹 Xử lý lỗi Author không tồn tại
    @ExceptionHandler(AuthorNotFoundException.class)
    public ResponseEntity<String> handleAuthorNotFoundException(AuthorNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}