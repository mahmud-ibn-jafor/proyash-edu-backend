package com.proyashedu.identity.domain.model;

import com.proyashedu.identity.domain.model.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Setter
@Getter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,length = 150)
    private String fullName;

    @Column(nullable = false, unique = true,length = 255)
    private String email;

    @Column(nullable = false,length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    private boolean emailVerified=false;

    private Integer failedLoginAttempts=0;

    private LocalDateTime lastLoginAt;
    private LocalDateTime lockedUntil;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private  LocalDateTime deactivatedAt;

    @PrePersist
    public void initializeTimestamps() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }
    @PreUpdate
    public  void updateTimestamps() {
        this.updatedAt = LocalDateTime.now();
    }

}
