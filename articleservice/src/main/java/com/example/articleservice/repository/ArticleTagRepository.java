package com.example.articleservice.repository;

import com.example.articleservice.entity.ArticleTag;
import com.example.articleservice.entity.ArticleTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ArticleTagRepository extends JpaRepository<ArticleTag, ArticleTagId> {
    List<ArticleTag> findByArticleId(Long articleId);
    void deleteByArticleIdAndTagId(Long articleId, Long tagId);
}