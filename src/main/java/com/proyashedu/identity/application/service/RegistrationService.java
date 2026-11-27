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

import com.proyashedu.identity.domain.model.Role;
import com.proyashedu.identity.domain.model.UserRole;
import com.proyashedu.identity.domain.model.enums.RoleName;

import com.proyashedu.identity.domain.model.EmailVerificationToken;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.context.ApplicationEventPublisher;
import com.proyashedu.identity.application.event.EmailVerificationRequestedEvent;



import java.util.Locale;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final ApplicationEventPublisher eventPublisher;

    public RegistrationService(EmailVerificationTokenRepository emailVerificationTokenRepository,
                               UserRepository userRepository,
                               RoleRepository roleRepository,
                               UserRoleRepository userRoleRepository,
                               UserMapper userMapper,
                               PasswordEncoder passwordEncoder,
                               EmailVerificationService emailVerificationService,
                               ApplicationEventPublisher eventPublisher) {
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.eventPublisher = eventPublisher;
    }


    private User createUser(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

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

        return userRepository.save(user);
    }
    private void assignRole(User user, RoleName roleName) {

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException(
                        "Required role not found: " + roleName
                ));

        if (userRoleRepository.existsByUserIdAndRoleId(user.getId(), role.getId())) {
            return;
        }

        UserRole userRole = new UserRole();

        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setAssignedBy(null);

        userRoleRepository.save(userRole);
    }

    @Transactional
    public RegisterResponse registerStudent(RegisterRequest request) {

        User user = createUser(request);

        assignRole(user, RoleName.STUDENT);

        String rawToken = createVerificationToken(user);


        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(
                user.getEmail(),
                user.getFullName(),
                rawToken
        ));

        return userMapper.toRegisterResponse(user, true);
    }


    @Transactional
    public RegisterResponse registerTeacher(RegisterRequest request) {

        User user = createUser(request);

        assignRole(user, RoleName.TEACHER);

        String rawToken = createVerificationToken(user);

        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(
                user.getEmail(),
                user.getFullName(),
                rawToken
        ));

        return userMapper.toRegisterResponse(user, true);
    }

    private String createVerificationToken(User user) {

        // Generate raw token
        String rawToken = emailVerificationService.generateRawToken();

        // Hash the token
        String tokenHash = emailVerificationService.hashToken(rawToken);

        // Create verification token entity
        EmailVerificationToken verificationToken =
                new EmailVerificationToken();

        verificationToken.setUser(user);
        verificationToken.setTokenHash(tokenHash);
        verificationToken.setExpiresAt(
                Instant.now().plus(24, ChronoUnit.HOURS)
        );

        // Save hashed token
        emailVerificationTokenRepository.save(verificationToken);

        return rawToken;
    }



}
