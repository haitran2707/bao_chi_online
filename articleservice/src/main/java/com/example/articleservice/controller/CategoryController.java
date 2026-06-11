package com.example.articleservice.controller;

import com.example.articleservice.dto.CategoryDTO;
import com.example.articleservice.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    @Autowired
    private CategoryService service;

    // Mọi role đều có thể xem
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<CategoryDTO> getAll() {
        return service.getAll();
    }

    // Mọi role đều có thể xem
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<CategoryDTO> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.getById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Tạo category — chỉ EDITOR hoặc CHIEF_EDITOR
    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR','CHIEF_EDITOR')")
    public CategoryDTO create(@RequestBody CategoryDTO dto) {
        return service.create(dto);
    }

    // Cập nhật category — chỉ EDITOR hoặc CHIEF_EDITOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','CHIEF_EDITOR')")
    public ResponseEntity<CategoryDTO> update(@PathVariable Long id, @RequestBody CategoryDTO dto) {
        try {
            return ResponseEntity.ok(service.update(id, dto));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

     // Xóa category — chỉ CHIEF_EDITOR
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            service.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}