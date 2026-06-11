package com.example.mediaservice.repository;

import com.example.mediaservice.entity.Media;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, Long> {
}