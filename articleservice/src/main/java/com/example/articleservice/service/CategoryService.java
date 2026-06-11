package com.example.articleservice.service;

import com.example.articleservice.dto.CategoryDTO;
import com.example.articleservice.entity.Category;
import com.example.articleservice.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository repository;

    @Autowired
    private CategoryRepository categoryRepository;  // Để lấy parent

    public List<CategoryDTO> getAll() {
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CategoryDTO getById(Long id) {
        return repository.findById(id).map(this::toDTO).orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
    }

    public CategoryDTO create(CategoryDTO dto) {
        Category entity = toEntity(dto);
        return toDTO(repository.save(entity));
    }

    public CategoryDTO update(Long id, CategoryDTO dto) {
        Category entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
        entity.setName(dto.getName());
        entity.setSlug(dto.getSlug());
        entity.setIsActive(dto.getIsActive());
        if (dto.getParentId() != null) {
            Category parent = categoryRepository.findById(dto.getParentId()).orElseThrow(() -> new RuntimeException("Không tìm thấy parent"));
            entity.setParent(parent);
        }
        entity.setUpdatedAt(LocalDateTime.now());
        return toDTO(repository.save(entity));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy danh mục với ID: " + id);
        }
        repository.deleteById(id);
    }

    private CategoryDTO toDTO(Category entity) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setSlug(entity.getSlug());
        dto.setParentId(entity.getParent() != null ? entity.getParent().getId() : null);
        dto.setIsActive(entity.getIsActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private Category toEntity(CategoryDTO dto) {
        Category entity = new Category();
        entity.setName(dto.getName());
        entity.setSlug(dto.getSlug());
        entity.setIsActive(dto.getIsActive());
        if (dto.getParentId() != null) {
            Category parent = categoryRepository.findById(dto.getParentId()).orElseThrow(() -> new RuntimeException("Không tìm thấy parent"));
            entity.setParent(parent);
        }
        return entity;
    }
}