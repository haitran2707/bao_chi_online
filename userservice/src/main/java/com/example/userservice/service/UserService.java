package com.example.userservice.service;

import com.example.userservice.dto.UserRequestDto;
import com.example.userservice.dto.UserResponseDto;
import com.example.userservice.entity.User;
import com.example.userservice.event.UserCreatedEvent;
import com.example.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routingkey}")
    private String routingKey;

    // Ánh xạ entity sang DTO
    private UserResponseDto toResponseDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setAvatar(user.getAvatar());
        dto.setProvider(user.getProvider());
        dto.setExternalId(user.getExternalId());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }

    // Tạo người dùng (admin)
    public UserResponseDto createUser(UserRequestDto dto) {
        if (userRepository.findByUsername(dto.getUsername()).isPresent() ||
            userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Tên người dùng hoặc email đã tồn tại");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword() != null ? passwordEncoder.encode(dto.getPassword()) : null);
        user.setFullName(dto.getFullName());
        user.setAvatar(dto.getAvatar());
        user.setProvider(User.Provider.LOCAL);
        user.setRole(dto.getRole() != null ? dto.getRole() : User.Role.READER);
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : User.Status.ACTIVE);

        user = userRepository.save(user);

        //  Nếu user có role = AUTHOR thì phát sự kiện
        if ("AUTHOR".equals(user.getRole().name())) {
            UserCreatedEvent event = new UserCreatedEvent(user.getId(), user.getEmail(), user.getRole().name(), user.getFullName());
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
            System.out.println("===> Sent event: " + event);
        }
        return toResponseDto(user);
    }

    // Tạo người dùng từ OAuth2 (client)
    public User createOrUpdateOAuth2User(String externalId, String email, String fullName, String avatarUrl, User.Provider provider) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            user = new User();
            user.setExternalId(externalId);
            user.setEmail(email);
            user.setFullName(fullName);
            user.setAvatar(avatarUrl);
            user.setProvider(provider);
            user.setRole(User.Role.READER);// mặc định READER
            user.setUsername(email != null ? email : externalId); 
        }  else {
            user.setFullName(fullName);
            user.setAvatar(avatarUrl);
        }

        return userRepository.save(user);
    }

    // Lấy tất cả người dùng (admin)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    // Lấy người dùng theo ID
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng với ID: " + id));
        return toResponseDto(user);
    }

    // Lấy người dùng theo email
    public UserResponseDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy user với email: " + email));
        return toResponseDto(user); 
    }

    // Cập nhật người dùng (admin hoặc client)
    public UserResponseDto updateUser(Long id, UserRequestDto dto, boolean isAdmin) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng với ID: " + id));

    if (isAdmin) {
        // Nếu user bị sửa là READER
        if (user.getRole() == User.Role.READER) {
            // Nếu admin cố sửa các trường khác status -> báo lỗi
            if (dto.getUsername() != null || dto.getEmail() != null || dto.getFullName() != null 
                    || dto.getAvatar() != null || dto.getPassword() != null || dto.getRole() != null) {
                throw new RuntimeException("Admin chỉ được phép cập nhật trạng thái (status) của CLIENT.");
            }
            // Cho phép admin sửa status
            if (dto.getStatus() != null) {
                user.setStatus(dto.getStatus());
            }
        } else {
            // Nếu không phải CLIENT ( EDITOR, AUTHOR, CHIEF_EDITOR) → admin có toàn quyền
            user.setUsername(dto.getUsername());
            user.setEmail(dto.getEmail());
            if (dto.getPassword() != null) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }
            user.setFullName(dto.getFullName());
            user.setAvatar(dto.getAvatar());
            if (dto.getRole() != null) {
                user.setRole(dto.getRole());
            }
            if (dto.getStatus() != null) {
                user.setStatus(dto.getStatus());
            }
        }
    } else {
        // Người dùng tự cập nhật
        user.setFullName(dto.getFullName());
        user.setAvatar(dto.getAvatar());
    }

    user = userRepository.save(user);
    return toResponseDto(user);
    }


    // Xóa người dùng (admin)
    public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
        throw new RuntimeException("Không tìm thấy người dùng với ID: " + id);
    }
    userRepository.deleteById(id);
    }
}