
package com.proyashedu.identity.api.controller;

import com.proyashedu.identity.api.dto.request.RegisterRequest;
import com.proyashedu.identity.api.dto.request.LoginRequest;
import com.proyashedu.identity.api.dto.request.VerifyEmailRequest;

import com.proyashedu.identity.api.dto.response.RegisterResponse;
import com.proyashedu.identity.api.dto.response.LoginResponse;
import com.proyashedu.identity.api.dto.response.VerifyEmailResponse;

import com.proyashedu.identity.application.service.RegistrationService;
import com.proyashedu.identity.application.service.AuthenticationService;
import com.proyashedu.identity.application.service.EmailVerificationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final AuthenticationService authenticationService;
    private final EmailVerificationService emailVerificationService;

    public AuthController(
            RegistrationService registrationService,
            AuthenticationService authenticationService,
            EmailVerificationService emailVerificationService
    ) {
        this.registrationService = registrationService;
        this.authenticationService = authenticationService;
        this.emailVerificationService = emailVerificationService;
    }

    // Student Registration
    @PostMapping("/register/student")
    public ResponseEntity<RegisterResponse> registerStudent(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response =
                registrationService.registerStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Teacher Registration
    @PostMapping("/register/teacher")
    public ResponseEntity<RegisterResponse> registerTeacher(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response =
                registrationService.registerTeacher(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Email Verification
    @PostMapping("/verify-email")
    public ResponseEntity<VerifyEmailResponse> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request
    ) {
        emailVerificationService.verifyEmail(request.getToken());

        VerifyEmailResponse response = VerifyEmailResponse.builder()
                .message("Email verified successfully")
                .emailVerified(true)
                .build();

        return ResponseEntity.ok(response);
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = authenticationService.login(request);

        return ResponseEntity.ok(response);
    }
}
