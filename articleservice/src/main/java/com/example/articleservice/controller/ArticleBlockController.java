package com.example.articleservice.controller;

import com.example.articleservice.dto.ArticleBlockDTO;
import com.example.articleservice.exception.MediaNotFoundException;
import com.example.articleservice.service.ArticleBlockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/articles/{articleId}/blocks")
public class ArticleBlockController {

    @Autowired
    private ArticleBlockService service;

    // Lấy tất cả block của một article
    @GetMapping
    public List<ArticleBlockDTO> getAll(@PathVariable Long articleId) {
        return service.getBlocksByArticle(articleId);
    }

    // Lấy block theo id trong article
    @GetMapping("/{blockId}")
    public ArticleBlockDTO getById(@PathVariable Long articleId,
                                   @PathVariable Long blockId) {
        return service.getById(articleId, blockId);
    }

    // Thêm block mới vào article
    @PostMapping
    public ArticleBlockDTO create(@PathVariable Long articleId,
                                  @RequestBody ArticleBlockDTO dto) {
        return service.addBlockToArticle(articleId, dto);
    }

    // Cập nhật block
    @PutMapping("/{blockId}")
    public ArticleBlockDTO update(@PathVariable Long articleId,
                                  @PathVariable Long blockId,
                                  @RequestBody ArticleBlockDTO dto) {
        return service.update(articleId, blockId, dto);
    }

    // Xóa block
    @DeleteMapping("/{blockId}")
    public ResponseEntity<Void> delete(@PathVariable Long articleId,
                                       @PathVariable Long blockId) {
        service.delete(articleId, blockId);
        return ResponseEntity.noContent().build();
    }

    // Xử lý ngoại lệ liên quan Media
    @ExceptionHandler(MediaNotFoundException.class)
    public ResponseEntity<String> handleMediaNotFoundException(MediaNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}