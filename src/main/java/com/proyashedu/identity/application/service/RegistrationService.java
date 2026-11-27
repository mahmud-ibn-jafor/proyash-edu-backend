package com.proyashedu.identity.application.service;


import com.proyashedu.identity.application.mapper.UserMapper;
import com.proyashedu.identity.domain.model.User;
import com.proyashedu.identity.domain.model.enums.AccountStatus;
import com.proyashedu.identity.domain.repository.EmailVerificationTokenRepository;
import com.proyashedu.identity.domain.repository.RoleRepository;
import com.proyashedu.identity.domain.repository.UserRepository;
import com.proyashedu.identity.domain.repository.UserRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.proyashedu.identity.api.dto.request.RegisterRequest;
import com.proyashedu.identity.api.dto.response.RegisterResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(EmailVerificationTokenRepository emailVerificationTokenRepository,
                               UserRepository userRepository,
                               RoleRepository roleRepository,
                               UserRoleRepository userRoleRepository,
                               UserMapper userMapper,
                               PasswordEncoder passwordEncoder) {
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        // Normalize email
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check whether email already exists
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Unable to register with this email address"
            );
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = userMapper.toEntity(request);

        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setStatus(AccountStatus.PENDING_VERIFICATION);
        user.setEmailVerified(false);
        user.setFailedLoginAttempts(0);

        User savedUser = userRepository.save(user);

        // More registration steps will follow here
    }
}
