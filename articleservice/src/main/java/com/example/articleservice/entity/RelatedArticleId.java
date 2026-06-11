package com.example.articleservice.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RelatedArticleId implements Serializable {
    private Long article;
    private Long relatedArticle;
}