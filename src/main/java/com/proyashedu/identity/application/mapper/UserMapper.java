package com.proyashedu.identity.application.mapper;

import com.proyashedu.identity.api.dto.request.RegisterRequest;
import com.proyashedu.identity.api.dto.response.RegisterResponse;
import com.proyashedu.identity.domain.model.User;
import org.springframework.stereotype.Component;

@Component

public class UserMapper {

    public User toEntity(RegisterRequest request) {
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        return user;
    }
    public RegisterResponse toRegisterResponse(User user,boolean emailVerificationRequired) {
        return RegisterResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .status(user.getStatus())
                .emailVerificationRequired(emailVerificationRequired)
                .build();
    }
}
