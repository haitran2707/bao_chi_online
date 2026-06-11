package com.example.commentservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import com.example.commentservice.config.FeignClientConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name=  "userservice-client",  contextId = "userClient", url = "http://localhost:8081", configuration = FeignClientConfig.class)
public interface UserClient {
    /**
     * Lấy userId từ email
     */
    @GetMapping("/client/users/email/{email}/id")
    Long getUserIdByEmail(@PathVariable("email") String email);

    /**
     * Kiểm tra user có role READER
     */
    @GetMapping("/client/users/{userId}/isReader")
    Boolean isReader(@PathVariable("userId") Long userId);
}