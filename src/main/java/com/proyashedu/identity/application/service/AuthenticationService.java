package com.proyashedu.identity.application.service;


import com.proyashedu.identity.domain.model.enums.AccountStatus;
import com.proyashedu.identity.infrastructure.security.JwtProperties;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;

import com.proyashedu.identity.api.dto.request.LoginRequest;
import com.proyashedu.identity.api.dto.response.LoginResponse;
import com.proyashedu.identity.infrastructure.security.CustomUserDetails;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Locale;
import org.springframework.transaction.annotation.Transactional;

import com.proyashedu.identity.domain.model.RefreshToken;
import com.proyashedu.identity.domain.model.User;
import com.proyashedu.identity.domain.repository.UserRoleRepository;
import com.proyashedu.identity.domain.repository.RolePermissionRepository;

import java.util.List;
import java.util.UUID;


@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;
    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;



    public AuthenticationService(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            RefreshTokenService refreshTokenService,
            JwtProperties jwtProperties,
            UserRoleRepository userRoleRepository,
            RolePermissionRepository rolePermissionRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
        this.jwtProperties = jwtProperties;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;

    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        // Normalize email
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Authenticate user credentials
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        // Get authenticated user details
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        // Extract user permissions
        Collection<String> permissions = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Generate access token
        String accessToken = jwtTokenService.generateAccessToken(
                userDetails.getUser().getId(),
                permissions
        );

        // Generate refresh token
        String refreshToken = refreshTokenService.createRefreshToken(
                userDetails.getUser()
        );

        // Return login response
        return new LoginResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtProperties.getAccessTokenExpiration().toSeconds()
        );
    }

    @Transactional
    public LoginResponse refreshTokens(String rawRefreshToken) {

        RefreshToken oldToken =
                refreshTokenService.validateRefreshToken(rawRefreshToken);

        User user = oldToken.getUser();
        if (user.getStatus() != AccountStatus.ACTIVE
                || !user.isEmailVerified()) {
            throw new IllegalStateException("User account is not active");
        }

        List<String> permissions = userRoleRepository
                .findByUserId(user.getId())
                .stream()
                .flatMap(userRole ->
                        rolePermissionRepository
                                .findByRoleId(userRole.getRole().getId())
                                .stream()
                )
                .map(rolePermission ->
                        rolePermission.getPermission().getCode()
                )
                .distinct()
                .toList();

        String newAccessToken = jwtTokenService.generateAccessToken(
                user.getId(),
                permissions
        );

        String newRefreshToken =
                refreshTokenService.rotateRefreshToken(rawRefreshToken);

        return new LoginResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer",
                jwtProperties.getAccessTokenExpiration().toSeconds()
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {

        refreshTokenService.revokeRefreshToken(rawRefreshToken);
    }

    @Transactional
    public void logoutAll(UUID userId) {

        refreshTokenService.revokeAllRefreshTokens(userId);
    }


}
