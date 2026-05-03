package com.scheduler.core.domain;

import jakarta.persistence.*;
import com.scheduler.common.enums.UserRole;
import java.time.LocalDateTime;


@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private UserRole role = UserRole.USER;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id;}
    public void setId(Long id) { this.id = id;}

    public String getUsername() { return username;}
    public void setUsername(String username) { this.username = username;}

    public String getEmail() { return email;}
    public void setEmail(String email) { this.email = email;}

    public String getPasswordHash() { return passwordHash;}
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash;}

    public UserRole getRole() { return role;}
    public void setRole(UserRole role) { this.role = role;}

    public boolean getIsActive() { return isActive;}
    public void setIsActive(boolean isActive) { this.isActive = isActive;}

    public LocalDateTime getCreatedAt() { return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt;}
}
