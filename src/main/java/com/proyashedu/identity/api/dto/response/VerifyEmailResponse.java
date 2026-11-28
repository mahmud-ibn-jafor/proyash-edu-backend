
package com.proyashedu.identity.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class VerifyEmailResponse {

    private String message;
    private boolean emailVerified;
}
