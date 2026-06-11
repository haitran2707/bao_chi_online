package com.example.articleservice.repository;

import com.example.articleservice.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    // Lấy tất cả bài viết theo categoryId
    List<Article> findByCategoryId(Long categoryId);

    // Lấy 1 bài viết theo id và categoryId (đảm bảo article thuộc đúng category)
    Optional<Article> findByIdAndCategoryId(Long id, Long categoryId);
}