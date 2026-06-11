package com.example.articleservice.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "mediaservice", url = "http://localhost:8084")
public interface MediaClient {

    @GetMapping("/media/{id}")
    String getMediaById(@PathVariable("id") Long id);
}