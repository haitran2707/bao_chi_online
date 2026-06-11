package com.example.articleservice.repository;

import com.example.articleservice.entity.ArticleBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArticleBlockRepository extends JpaRepository<ArticleBlock, Long> {
    List<ArticleBlock> findByArticleId(Long articleId);
}