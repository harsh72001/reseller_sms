package com.hti.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Basic details of the reseller (step 1 of sign-up)")
public class SignupProfileRequest {

    @Schema(description = "Unique username. Also used for the default domain: username.<domain>", example = "acmesms")
    @NotBlank(message = "Username is required")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9-]{1,28}[A-Za-z0-9]$",
            message = "Username must be 3-30 characters: letters, numbers or hyphen, starting with a letter")
    private String username;

    @Schema(description = "Mobile number with country code, digits only", example = "919876543210")
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Enter a valid mobile number")
    private String mobile;

    @Schema(description = "Email address", example = "owner@acmesms.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 150, message = "Email is too long")
    private String email;
}
