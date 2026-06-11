package com.example.articleservice.controller;

import com.example.articleservice.dto.ArticleTagDTO;
import com.example.articleservice.service.ArticleTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/articles/{articleId}/tags")
public class ArticleTagController {

    @Autowired
    private ArticleTagService service;

    // Lấy tất cả tag của 1 article
    @GetMapping
    public List<ArticleTagDTO> getAllByArticle(@PathVariable Long articleId) {
        return service.getAllByArticleId(articleId);
    }

    // Gắn tag vào article
    @PostMapping("/{tagId}")
    public ArticleTagDTO addTagToArticle(@PathVariable Long articleId,
                                         @PathVariable Long tagId) {
        return service.create(articleId, tagId);
    }

    // Xóa tag khỏi article
    @DeleteMapping("/{tagId}")
    public ResponseEntity<Void> removeTagFromArticle(@PathVariable Long articleId,
                                                     @PathVariable Long tagId) {
        service.delete(articleId, tagId);
        return ResponseEntity.noContent().build();
    }
}