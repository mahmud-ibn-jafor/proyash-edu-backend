
package com.proyashedu.identity.api.dto.request;

import com.proyashedu.identity.api.dto.validation.PasswordMatches;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@PasswordMatches
public class RegisterRequest {

    @NotBlank
    @Size(min = 2, max = 150)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Size(min = 8, max = 128)
    @Pattern(
            regexp = "(?s)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*",
            message = "Password must include uppercase and lowercase letters, a digit, and a special character"
    )
    private String password;

    @NotBlank
    @Size(min = 8, max = 128)
    private String confirmPassword;
}
