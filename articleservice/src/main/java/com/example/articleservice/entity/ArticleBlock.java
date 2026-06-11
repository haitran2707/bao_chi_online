package com.example.articleservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "article_blocks")
@Data
public class ArticleBlock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BlockType type;

    @Column(columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "media_id")
    private Long mediaId;

    @Column(columnDefinition = "JSON")
    private String metadata;

    private Integer position = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum BlockType {
        TEXT, IMAGE, VIDEO, AUDIO
    }
}