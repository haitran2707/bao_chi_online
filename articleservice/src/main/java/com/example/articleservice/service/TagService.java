package com.example.articleservice.service;

import com.example.articleservice.dto.TagDTO;
import com.example.articleservice.entity.Tag;
import com.example.articleservice.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagService {

    @Autowired
    private TagRepository repository;

    // 🔹 Lấy tất cả tag
    public List<TagDTO> getAll() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 🔹 Lấy tag theo ID
    public TagDTO getById(Long id) {
        Tag entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tag với ID: " + id));
        return toDTO(entity);
    }

    // 🔹 Tạo tag mới (EDITOR hoặc CHIEF_EDITOR)
    public TagDTO create(TagDTO dto) {
        // Kiểm tra trùng tên tag
        if (repository.existsByNameIgnoreCase(dto.getName())) {
            throw new RuntimeException("Tag với tên '" + dto.getName() + "' đã tồn tại");
        }

        Tag entity = toEntity(dto);
        return toDTO(repository.save(entity));
    }

    // 🔹 Cập nhật tag (EDITOR hoặc CHIEF_EDITOR)
    public TagDTO update(Long id, TagDTO dto) {
        Tag entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tag với ID: " + id));

        // Nếu đổi tên, kiểm tra trùng
        if (!entity.getName().equalsIgnoreCase(dto.getName()) &&
            repository.existsByNameIgnoreCase(dto.getName())) {
            throw new RuntimeException("Tag với tên '" + dto.getName() + "' đã tồn tại");
        }

        entity.setName(dto.getName());
        return toDTO(repository.save(entity));
    }

    // 🔹 Xóa tag (CHIEF_EDITOR)
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy tag với ID: " + id);
        }
        repository.deleteById(id);
    }

    // 🔹 Chuyển đổi Entity → DTO
    private TagDTO toDTO(Tag entity) {
        TagDTO dto = new TagDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        return dto;
    }

    // 🔹 Chuyển đổi DTO → Entity
    private Tag toEntity(TagDTO dto) {
        Tag entity = new Tag();
        entity.setName(dto.getName());
        return entity;
    }
}