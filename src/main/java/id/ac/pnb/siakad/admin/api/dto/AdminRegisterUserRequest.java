package id.ac.pnb.siakad.admin.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AdminRegisterUserRequest(
    @NotBlank(message = "email is required") @Email(message = "email must be valid") String email,

    @NotBlank(message = "role is required") String role) {
}
