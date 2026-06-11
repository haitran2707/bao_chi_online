package com.example.authorservice.controller;

import com.example.authorservice.dto.AuthorRequestDTO;
import com.example.authorservice.dto.AuthorResponseDTO;
import com.example.authorservice.service.AuthorService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/authors")
public class AuthorController {

    @Autowired
    private AuthorService authorService;

    //  Create (chỉ CHIEF_EDITOR)
    @PostMapping
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<AuthorResponseDTO> createAuthor(@RequestBody AuthorRequestDTO authorRequestDTO) {
        AuthorResponseDTO createdAuthor = authorService.createAuthor(authorRequestDTO);
        return ResponseEntity.ok(createdAuthor);
    }

    //  Read all (chỉ  CHIEF_EDITOR)
    @GetMapping
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<List<AuthorResponseDTO>> getAllAuthors() {
        List<AuthorResponseDTO> authors = authorService.getAllAuthors();
        return ResponseEntity.ok(authors);
    }

    //  Read by ID  (chỉ EDITOR & CHIEF_EDITOR)
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','CHIEF_EDITOR')")
    public ResponseEntity<AuthorResponseDTO> getAuthorById(@PathVariable Long id) {
        try {
            AuthorResponseDTO author = authorService.getAuthorById(id);
            return ResponseEntity.ok(author);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //  Update (chỉ  CHIEF_EDITOR)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<AuthorResponseDTO> updateAuthor(@PathVariable Long id,
                                                          @RequestBody AuthorRequestDTO authorRequestDTO) {
        try {
            AuthorResponseDTO updatedAuthor = authorService.updateAuthor(id, authorRequestDTO);
            return ResponseEntity.ok(updatedAuthor);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //  Delete (chỉ CHIEF_EDITOR, vì giống như admin)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CHIEF_EDITOR')")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        try {
            authorService.deleteAuthor(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Xem profile bản thân (AUTHOR)
    @GetMapping("/me")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<AuthorResponseDTO> getMyProfile(Principal principal) {
        String username = principal.getName();
        AuthorResponseDTO author = authorService.getAuthorByUsername(username);
        return ResponseEntity.ok(author);
    }

    // Cập nhật profile bản thân (AUTHOR)
    @PutMapping("/me")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<AuthorResponseDTO> updateMyProfile(
            Principal principal,
            @Valid @RequestBody AuthorRequestDTO authorRequestDTO) {
        String username = principal.getName();
        AuthorResponseDTO updatedAuthor = authorService.updateAuthorByUsername(username, authorRequestDTO);
        return ResponseEntity.ok(updatedAuthor);
    }
}