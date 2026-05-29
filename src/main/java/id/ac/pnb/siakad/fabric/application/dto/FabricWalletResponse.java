package id.ac.pnb.siakad.fabric.application.dto;

import java.util.UUID;

public record FabricWalletResponse(
    UUID id,
    String enrollmentId,
    String organizationId,
    String certificatePem,
    EncryptedData encryptedPrivateKey,
    EncryptedData encryptedDek,
    String webauthnCredentialId
) {}
