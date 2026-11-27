
package com.proyashedu.identity.api.dto.response;
import com.proyashedu.identity.domain.model.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class RegisterResponse {

    private UUID userId;
    private String fullName;
    private String email;
    private AccountStatus status;
    private boolean emailVerificationRequired;
}
