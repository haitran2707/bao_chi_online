package com.example.articleservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "article_tags")
@Data
@IdClass(ArticleTagId.class)
public class ArticleTag {
    @Id
    @ManyToOne
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Id
    @ManyToOne
    @JoinColumn(name = "tag_id", nullable = false)
    private Tag tag;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}