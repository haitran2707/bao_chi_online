package com.example.authorservice.event;

import com.example.authorservice.dto.AuthorRequestDTO;
import com.example.authorservice.service.AuthorService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {

    private final AuthorService authorService;

    public UserEventListener(AuthorService authorService) {
        this.authorService = authorService;
    }

    // Lắng nghe sự kiện UserCreatedEvent từ RabbitMQ
    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void handleUserCreated(UserCreatedEvent event) {
        System.out.println("===> Received event: " + event);

        // Chỉ tạo Author nếu role = AUTHOR
        if ("AUTHOR".equals(event.getRole())) {
            AuthorRequestDTO dto = new AuthorRequestDTO();
            dto.setUserId(event.getUserId());     // ánh xạ sang userId
            dto.setEmail(event.getEmail());       // ánh xạ email
            dto.setFullName(event.getFullName());
            // Gọi service để tạo author trong DB
            authorService.createAuthor(dto);

            System.out.println("===> Author created for userId: " + event.getUserId());

            try {
    } catch (Exception e) {
        System.err.println("❌ Error in listener: " + e.getMessage());
    }
        }
    }
}