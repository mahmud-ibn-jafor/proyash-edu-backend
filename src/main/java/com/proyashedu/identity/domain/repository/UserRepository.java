package com.proyashedu.identity.domain.repository;

import com.proyashedu.identity.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailAndIdNot(String email, UUID id);
    boolean existsByEmail(String email);
}
