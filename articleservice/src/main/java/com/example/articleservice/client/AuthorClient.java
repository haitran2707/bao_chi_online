package com.example.articleservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.articleservice.config.FeignAuthorClientConfig;
import com.example.articleservice.dto.AuthorResponseDTO;

@FeignClient(name = "authorservice", url = "http://localhost:8082", configuration = FeignAuthorClientConfig.class)
public interface AuthorClient {

    @GetMapping("/authors/{id}")
    AuthorResponseDTO getAuthorById(@PathVariable("id") Long id);
}