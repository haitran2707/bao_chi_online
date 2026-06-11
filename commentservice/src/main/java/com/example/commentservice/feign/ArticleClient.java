package com.example.commentservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "articleservice", url = "http://localhost:8083")
public interface ArticleClient {
    @GetMapping("/categories/{categoryId}/articles/{articleId}")
    Object getArticleById(@PathVariable Long categoryId, @PathVariable Long articleId);
    default boolean existsById(Long categoryId, Long articleId) {
        try {
            return getArticleById(categoryId, articleId) != null;
        } catch (Exception e) {
            return false;
        }
    }
}