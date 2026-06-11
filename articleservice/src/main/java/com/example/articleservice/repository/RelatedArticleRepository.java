package com.example.articleservice.repository;

import com.example.articleservice.entity.RelatedArticle;
import com.example.articleservice.entity.RelatedArticleId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelatedArticleRepository extends JpaRepository<RelatedArticle, RelatedArticleId> {
    List<RelatedArticle> findByArticleId(Long articleId);

    void deleteByArticleIdAndRelatedArticleId(Long articleId, Long relatedArticleId);
}