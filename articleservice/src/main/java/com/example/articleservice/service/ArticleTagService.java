package com.example.articleservice.service;

import com.example.articleservice.dto.ArticleTagDTO;
import com.example.articleservice.entity.Article;
import com.example.articleservice.entity.ArticleTag;
import com.example.articleservice.entity.Tag;
import com.example.articleservice.repository.ArticleRepository;
import com.example.articleservice.repository.ArticleTagRepository;
import com.example.articleservice.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleTagService {
    @Autowired
    private ArticleTagRepository repository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private TagRepository tagRepository;

    // Lấy tất cả tags của một article
    public List<ArticleTagDTO> getAllByArticleId(Long articleId) {
        return repository.findByArticleId(articleId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Gắn tag vào article
    public ArticleTagDTO create(Long articleId, Long tagId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found" + articleId));
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found" + tagId));

        ArticleTag entity = new ArticleTag();
        entity.setArticle(article);
        entity.setTag(tag);

        return toDTO(repository.save(entity));
    }

    // Xóa tag khỏi article
    public void delete(Long articleId, Long tagId) {
        repository.deleteByArticleIdAndTagId(articleId, tagId);
    }

    // Convert Entity → DTO
    private ArticleTagDTO toDTO(ArticleTag entity) {
        ArticleTagDTO dto = new ArticleTagDTO();
        dto.setArticleId(entity.getArticle().getId());
        dto.setTagId(entity.getTag().getId());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}