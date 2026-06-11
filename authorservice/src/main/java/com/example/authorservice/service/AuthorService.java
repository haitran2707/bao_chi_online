package com.example.authorservice.service;

import com.example.authorservice.dto.AuthorRequestDTO;
import com.example.authorservice.dto.AuthorResponseDTO;
import com.example.authorservice.entity.Author;
import com.example.authorservice.repository.AuthorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthorService {

    @Autowired
    private AuthorRepository authorRepository;

    // Mapper từ entity -> ResponseDTO
    private AuthorResponseDTO mapToResponseDTO(Author author) {
        AuthorResponseDTO dto = new AuthorResponseDTO();
        dto.setId(author.getId());
        dto.setFullName(author.getFullName());
        dto.setEmail(author.getEmail());
        dto.setPhone(author.getPhone());
        dto.setBio(author.getBio());
        dto.setAddress(author.getAddress());
        return dto;
    }

    // Mapper từ RequestDTO -> entity
    private Author mapToEntity(AuthorRequestDTO dto) {
        Author author = new Author();
        author.setUserId(dto.getUserId());
        author.setFullName(dto.getFullName());
        author.setEmail(dto.getEmail());
        author.setPhone(dto.getPhone());
        author.setBio(dto.getBio());
        author.setAddress(dto.getAddress());
        return author;
    }

    // =================== CRUD cho CHIEF_EDITOR ===================

    // Create
    public AuthorResponseDTO createAuthor(AuthorRequestDTO authorRequestDTO) {
        Author author = mapToEntity(authorRequestDTO);
        author.setCreatedAt(LocalDateTime.now());
        author.setUpdatedAt(LocalDateTime.now());
        Author savedAuthor = authorRepository.save(author);
        return mapToResponseDTO(savedAuthor);
    }

    // Read all
    public List<AuthorResponseDTO> getAllAuthors() {
        return authorRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Read by ID
    public AuthorResponseDTO getAuthorById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id " + id));
        return mapToResponseDTO(author);
    }

    // Update
    public AuthorResponseDTO updateAuthor(Long id, AuthorRequestDTO authorRequestDTO) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id " + id));
        author.setFullName(authorRequestDTO.getFullName());
        author.setEmail(authorRequestDTO.getEmail());
        author.setPhone(authorRequestDTO.getPhone());
        author.setBio(authorRequestDTO.getBio());
        author.setAddress(authorRequestDTO.getAddress());
        author.setUpdatedAt(LocalDateTime.now());
        Author updatedAuthor = authorRepository.save(author);
        return mapToResponseDTO(updatedAuthor);
    }

    // Delete
    public void deleteAuthor(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id " + id));
        authorRepository.delete(author);
    }

    // =================== Self-service cho AUTHOR ===================

    // Xem profile bản thân
    public AuthorResponseDTO getAuthorByUsername(String username) {
        Author author = authorRepository.findByEmail(username)
                .orElseThrow(() -> new AuthorNotFoundException("Author not found with email: " + username));
        return mapToResponseDTO(author);
    }

    // Cập nhật profile bản thân
    public AuthorResponseDTO updateAuthorByUsername(String username, AuthorRequestDTO dto) {
        Author author = authorRepository.findByEmail(username)
                .orElseThrow(() -> new AuthorNotFoundException("Author not found with email: " + username));

        // Chỉ cập nhật các field mà AUTHOR được phép
        author.setFullName(dto.getFullName());
        author.setPhone(dto.getPhone());
        author.setBio(dto.getBio());
        author.setAddress(dto.getAddress());
        author.setUpdatedAt(LocalDateTime.now());

        Author updatedAuthor = authorRepository.save(author);
        return mapToResponseDTO(updatedAuthor);
    }

    // Custom exception để xử lý khi không tìm thấy author
    class AuthorNotFoundException extends RuntimeException {
        public AuthorNotFoundException(String message) {
        super(message);
        }
    }
}