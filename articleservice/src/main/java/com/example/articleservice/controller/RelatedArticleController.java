package com.example.articleservice.controller;

import com.example.articleservice.dto.RelatedArticleDTO;
import com.example.articleservice.service.RelatedArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/articles/{articleId}/related")
public class RelatedArticleController {
    @Autowired
    private RelatedArticleService service;

    // Lấy tất cả related articles của 1 article
    @GetMapping
    public List<RelatedArticleDTO> getAll(@PathVariable Long articleId) {
        return service.getAllByArticle(articleId);
    }

    // Thêm 1 related article vào 1 article
    @PostMapping("/{relatedArticleId}")
    public RelatedArticleDTO create(@PathVariable Long articleId,
                                    @PathVariable Long relatedArticleId) {
        return service.create(articleId, relatedArticleId);
    }

    // Xóa mối quan hệ giữa articleId và relatedArticleId
    @DeleteMapping("/{relatedArticleId}")
    public ResponseEntity<Void> delete(@PathVariable Long articleId,
                                       @PathVariable Long relatedArticleId) {
        service.delete(articleId, relatedArticleId);
        return ResponseEntity.noContent().build();
    }
}