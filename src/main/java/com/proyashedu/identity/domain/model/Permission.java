package com.proyashedu.identity.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Setter
@Getter
@NoArgsConstructor
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;
    @Column(length = 300)
    private String description;
    @Column(nullable = false)
    private Instant createdAt;


    @PrePersist
    public void initializeCreatedAt() {
        this.createdAt = Instant.now();
    }


}
