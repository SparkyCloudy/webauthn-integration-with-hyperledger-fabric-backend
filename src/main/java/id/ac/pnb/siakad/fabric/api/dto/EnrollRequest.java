package id.ac.pnb.siakad.fabric.api.dto;

import id.ac.pnb.siakad.fabric.application.dto.EncryptedData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnrollRequest(
    @NotBlank String enrollmentId,
    @NotBlank String enrollmentSecret,
    @NotBlank String publicKeyPem,
    @NotBlank String certificateSigningRequest,
    @NotNull @Valid EncryptedData encryptedPrivateKey,
    @NotNull @Valid EncryptedData encryptedDek,
    @NotBlank String webauthnCredentialId
) {}
