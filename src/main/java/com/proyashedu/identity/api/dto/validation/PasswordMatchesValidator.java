
package com.proyashedu.identity.api.dto.validation;

import com.proyashedu.identity.api.dto.request.RegisterRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Objects;

public class PasswordMatchesValidator
        implements ConstraintValidator<PasswordMatches, RegisterRequest> {

    @Override
    public boolean isValid(
            RegisterRequest request,
            ConstraintValidatorContext context
    ) {

        if (request == null) {
            return true;
        }

        return request.getPassword() != null
                && request.getConfirmPassword() != null
                && Objects.equals(
                request.getPassword(),
                request.getConfirmPassword()
        );
    }
}
