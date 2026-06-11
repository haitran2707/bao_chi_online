package com.example.articleservice.service;

import com.example.articleservice.client.MediaClient;
import com.example.articleservice.dto.ArticleBlockDTO;
import com.example.articleservice.entity.Article;
import com.example.articleservice.entity.ArticleBlock;
import com.example.articleservice.exception.MediaNotFoundException;
import com.example.articleservice.repository.ArticleBlockRepository;
import com.example.articleservice.repository.ArticleRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleBlockService {

    @Autowired
    private ArticleBlockRepository repository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private MediaClient mediaClient;

    // 🔹 Lấy tất cả block của 1 article
    public List<ArticleBlockDTO> getBlocksByArticle(Long articleId) {
        return repository.findByArticleId(articleId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 🔹 Lấy block theo ID trong 1 article
    public ArticleBlockDTO getById(Long articleId, Long blockId) {
        ArticleBlock block = repository.findById(blockId)
                .orElseThrow(() -> new RuntimeException("ArticleBlock not found"));
        if (!block.getArticle().getId().equals(articleId)) {
            throw new RuntimeException("Block does not belong to this article");
        }
        return toDTO(block);
    }

    // 🔹 Tạo block trong 1 article
    public ArticleBlockDTO addBlockToArticle(Long articleId, ArticleBlockDTO dto) {
        validateMedia(dto.getMediaId());
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        ArticleBlock entity = toEntity(dto);
        entity.setArticle(article);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        return toDTO(repository.save(entity));
    }

    // 🔹 Cập nhật block trong 1 article
    public ArticleBlockDTO update(Long articleId, Long blockId, ArticleBlockDTO dto) {
        validateMedia(dto.getMediaId());
        ArticleBlock entity = repository.findById(blockId)
                .orElseThrow(() -> new RuntimeException("ArticleBlock not found"));

        if (!entity.getArticle().getId().equals(articleId)) {
            throw new RuntimeException("Block does not belong to this article");
        }

        entity.setType(dto.getType());
        entity.setContent(dto.getContent());
        entity.setMediaId(dto.getMediaId());
        entity.setMetadata(dto.getMetadata());
        entity.setPosition(dto.getPosition());
        entity.setUpdatedAt(LocalDateTime.now());

        return toDTO(repository.save(entity));
    }

    // 🔹 Xóa block trong 1 article
    public void delete(Long articleId, Long blockId) {
        ArticleBlock entity = repository.findById(blockId)
                .orElseThrow(() -> new RuntimeException("ArticleBlock not found"));

        if (!entity.getArticle().getId().equals(articleId)) {
            throw new RuntimeException("Block does not belong to this article");
        }

        repository.delete(entity);
    }

    // ✅ Helper methods
    private void validateMedia(Long mediaId) {
        try {
            mediaClient.getMediaById(mediaId);
        } catch (FeignException.NotFound ex) {
            throw new MediaNotFoundException("Media with ID " + mediaId + " not found");
        } catch (FeignException ex) {
            throw new RuntimeException("Error calling Media Service: " + ex.getMessage());
        }
    }

    private ArticleBlockDTO toDTO(ArticleBlock entity) {
        ArticleBlockDTO dto = new ArticleBlockDTO();
        dto.setId(entity.getId());
        dto.setArticleId(entity.getArticle() != null ? entity.getArticle().getId() : null);
        dto.setType(entity.getType());
        dto.setContent(entity.getContent());
        dto.setMediaId(entity.getMediaId());
        dto.setMetadata(entity.getMetadata());
        dto.setPosition(entity.getPosition());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private ArticleBlock toEntity(ArticleBlockDTO dto) {
        ArticleBlock entity = new ArticleBlock();
        entity.setType(dto.getType());
        entity.setContent(dto.getContent());
        entity.setMediaId(dto.getMediaId());
        entity.setMetadata(dto.getMetadata());
        entity.setPosition(dto.getPosition());
        return entity;
    }
}