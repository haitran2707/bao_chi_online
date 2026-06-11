package com.example.authorservice.repository;

import com.example.authorservice.entity.Author;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByEmail(String username);
    
}