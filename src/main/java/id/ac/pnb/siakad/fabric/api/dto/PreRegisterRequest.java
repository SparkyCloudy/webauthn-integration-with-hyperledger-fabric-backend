package id.ac.pnb.siakad.fabric.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PreRegisterRequest(
    @NotBlank @Email String email,
    @NotBlank String role
) {}
