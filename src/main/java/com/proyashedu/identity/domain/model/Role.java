package com.proyashedu.identity.domain.model;

import com.proyashedu.identity.domain.model.enums.RoleName;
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
public class Role {

    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private RoleName name;

    @Column(length = 300)
    private String description;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    public void initializeCreatedAt() {
        this.createdAt = Instant.now();
    }




}
