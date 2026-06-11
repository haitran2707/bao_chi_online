package com.example.articleservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "related_articles")
@Data
@IdClass(RelatedArticleId.class)
public class RelatedArticle {
    @Id
    @ManyToOne
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Id
    @ManyToOne
    @JoinColumn(name = "related_article_id", nullable = false)
    private Article relatedArticle;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}