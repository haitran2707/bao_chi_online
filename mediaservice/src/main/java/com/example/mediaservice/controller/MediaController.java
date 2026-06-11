package com.example.mediaservice.controller;

import com.example.mediaservice.dto.MediaRequestDTO;
import com.example.mediaservice.dto.MediaResponseDTO;
import com.example.mediaservice.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/media")
public class MediaController {

    @Autowired
    private MediaService mediaService;

    // Create
    @PostMapping
    @PreAuthorize("hasAnyRole('CHIEF_EDITOR', 'EDITOR', 'AUTHOR','EXPERT')")
    public ResponseEntity<MediaResponseDTO> createMedia(@RequestBody MediaRequestDTO mediaRequestDTO) {
        MediaResponseDTO createdMedia = mediaService.createMedia(mediaRequestDTO);
        return ResponseEntity.ok(createdMedia);
    }

    // Read all
    @GetMapping
    @PreAuthorize("hasAnyRole('CHIEF_EDITOR')")
    public ResponseEntity<List<MediaResponseDTO>> getAllMedia() {
        List<MediaResponseDTO> mediaList = mediaService.getAllMedia();
        return ResponseEntity.ok(mediaList);
    }

    // Read by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CHIEF_EDITOR', 'EDITOR', 'AUTHOR','EXPERT')")
    public ResponseEntity<MediaResponseDTO> getMediaById(@PathVariable Long id) {
        try {
            MediaResponseDTO media = mediaService.getMediaById(id);
            return ResponseEntity.ok(media);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Update
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CHIEF_EDITOR','EDITOR')")
    public ResponseEntity<MediaResponseDTO> updateMedia(@PathVariable Long id,
                                                        @RequestBody MediaRequestDTO mediaRequestDTO) {
        try {
            MediaResponseDTO updatedMedia = mediaService.updateMedia(id, mediaRequestDTO);
            return ResponseEntity.ok(updatedMedia);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<Void> deleteMedia(@PathVariable Long id) {
        try {
            mediaService.deleteMedia(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
