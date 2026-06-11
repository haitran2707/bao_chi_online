package com.example.articleservice.service;

import com.example.articleservice.dto.RelatedArticleDTO;
import com.example.articleservice.entity.Article;
import com.example.articleservice.entity.RelatedArticle;
import com.example.articleservice.repository.ArticleRepository;
import com.example.articleservice.repository.RelatedArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RelatedArticleService {
    @Autowired
    private RelatedArticleRepository repository;

    @Autowired
    private ArticleRepository articleRepository;

    /**
     * Lấy tất cả related articles của một article
     */
    public List<RelatedArticleDTO> getAllByArticle(Long articleId) {
        return repository.findByArticleId(articleId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Tạo quan hệ giữa articleId và relatedArticleId
     */
    public RelatedArticleDTO create(Long articleId, Long relatedArticleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found: " + articleId));

        Article relatedArticle = articleRepository.findById(relatedArticleId)
                .orElseThrow(() -> new RuntimeException("Related Article not found: " + relatedArticleId));

        RelatedArticle entity = new RelatedArticle();
        entity.setArticle(article);
        entity.setRelatedArticle(relatedArticle);

        return toDTO(repository.save(entity));
    }

    /**
     * Xóa quan hệ giữa articleId và relatedArticleId
     */
    public void delete(Long articleId, Long relatedArticleId) {
        repository.deleteByArticleIdAndRelatedArticleId(articleId, relatedArticleId);
    }

    // ================== Mapping ==================

    private RelatedArticleDTO toDTO(RelatedArticle entity) {
        RelatedArticleDTO dto = new RelatedArticleDTO();
        dto.setArticleId(entity.getArticle().getId());
        dto.setRelatedArticleId(entity.getRelatedArticle().getId());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}