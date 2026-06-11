package com.example.mediaservice.service;

import com.example.mediaservice.dto.MediaRequestDTO;
import com.example.mediaservice.dto.MediaResponseDTO;
import com.example.mediaservice.entity.Media;
import com.example.mediaservice.repository.MediaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MediaService {

    @Autowired
    private MediaRepository mediaRepository;

    // Mapper từ entity -> ResponseDTO
    private MediaResponseDTO mapToResponseDTO(Media media) {
        MediaResponseDTO dto = new MediaResponseDTO();
        dto.setId(media.getId());
        dto.setTitle(media.getTitle());
        dto.setType(media.getType());
        dto.setUrl(media.getUrl());
        dto.setDescription(media.getDescription());
        dto.setUploadedBy(media.getUploadedBy());
        dto.setUploadedAt(media.getUploadedAt());
        dto.setUpdatedAt(media.getUpdatedAt());
        return dto;
    }

    // Mapper từ RequestDTO -> entity
    private Media mapToEntity(MediaRequestDTO dto) {
        Media media = new Media();
        media.setTitle(dto.getTitle());
        media.setType(dto.getType());
        media.setUrl(dto.getUrl());
        media.setDescription(dto.getDescription());
        media.setUploadedBy(dto.getUploadedBy());
        return media;
    }

    // Create
    public MediaResponseDTO createMedia(MediaRequestDTO mediaRequestDTO) {
        Media media = mapToEntity(mediaRequestDTO);
        media.setUploadedAt(LocalDateTime.now());
        media.setUpdatedAt(LocalDateTime.now());
        Media savedMedia = mediaRepository.save(media);
        return mapToResponseDTO(savedMedia);
    }

    // Read all
    public List<MediaResponseDTO> getAllMedia() {
        return mediaRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Read by ID
    public MediaResponseDTO getMediaById(Long id) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Media not found with id: " + id));
        
        // Lấy thông tin người dùng hiện tại từ JWT
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        Long currentUserId = jwt.getClaim("userId");
        String role = jwt.getClaim("role");

        // Phân quyền
        if (!role.equals("CHIEF_EDITOR")) {
        // Nếu không phải chief_editor thì chỉ được xem media của chính mình
        if (!media.getUploadedBy().equals(currentUserId)) {
            throw new RuntimeException("Bạn không có quyền xem media này");
        }
    }      
        return mapToResponseDTO(media);
    }

    // Update
    public MediaResponseDTO updateMedia(Long id, MediaRequestDTO mediaRequestDTO) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Media not found with id: " + id));

         // Chỉ update nếu có giá trị mới
        if (mediaRequestDTO.getTitle() != null) {
            media.setTitle(mediaRequestDTO.getTitle());
        }
        if (mediaRequestDTO.getType() != null) {
            media.setType(mediaRequestDTO.getType());
        }
        if (mediaRequestDTO.getUrl() != null) {
            media.setUrl(mediaRequestDTO.getUrl());
        }
        if (mediaRequestDTO.getDescription() != null) {
            media.setDescription(mediaRequestDTO.getDescription());
        }
        media.setUpdatedAt(LocalDateTime.now());

        Media updatedMedia = mediaRepository.save(media);
        return mapToResponseDTO(updatedMedia);
    }

    // Delete
    public void deleteMedia(Long id) {
        if (!mediaRepository.existsById(id)) {
            throw new RuntimeException("Media not found with id: " + id);
        }
        mediaRepository.deleteById(id);
    }
}