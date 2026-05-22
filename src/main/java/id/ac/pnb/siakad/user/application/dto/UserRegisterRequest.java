package id.ac.pnb.siakad.user.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRegisterRequest(
    @NotBlank(message = "email is required") @Email(message = "email must be valid") String email,

    @NotBlank(message = "role is required") String role) {
}
