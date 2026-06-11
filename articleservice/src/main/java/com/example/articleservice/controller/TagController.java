package com.example.articleservice.controller;

import com.example.articleservice.dto.TagDTO;
import com.example.articleservice.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/tags")
public class TagController {

    @Autowired
    private TagService service;

    // 🔹 Mọi người (kể cả CLIENT, AUTHOR...) đều có thể xem danh sách tag
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<TagDTO> getAll() {
        return service.getAll();
    }

    // 🔹 Mọi người đều có thể xem chi tiết 1 tag
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public TagDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // 🔹 Chỉ EDITOR hoặc CHIEF_EDITOR mới được tạo tag mới
    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR','CHIEF_EDITOR')")
    public TagDTO create(@RequestBody TagDTO dto) {
        return service.create(dto);
    }

    // 🔹 Chỉ EDITOR hoặc CHIEF_EDITOR mới được sửa tag
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','CHIEF_EDITOR')")
    public TagDTO update(@PathVariable Long id, @RequestBody TagDTO dto) {
        return service.update(id, dto);
    }

    // 🔹 Chỉ CHIEF_EDITOR mới được xóa tag
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}