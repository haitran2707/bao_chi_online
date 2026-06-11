package com.example.userservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_role", columnList = "role"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_external_id", columnList = "externalId")
})
@Data // Lombok: sinh getter, setter, toString, equals, hashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=100)
    private String username;

    @Column(length=255)
    private String password;

    @Column(nullable=false, unique=true, length=150)
    private String email;

    @Column(name="full_name", length=150)
    private String fullName;

    private String avatar; // URL ảnh đại diện

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length=20)
    private Provider provider = Provider.LOCAL;

    @Column(name="external_id", length=255)
    private String externalId;

    @Enumerated(EnumType.STRING)
    @Column(length=20, nullable=false)
    private Role role;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length=20)
    private Status status = Status.ACTIVE;

    @Column(name="created_at")
    private LocalDateTime createdAt;

    @Column(name="updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum Provider { LOCAL, GOOGLE, FACEBOOK }
    public enum Role { EDITOR, CHIEF_EDITOR, READER, EXPERT, AUTHOR }
    public enum Status { ACTIVE, INACTIVE, BANNED }
}
