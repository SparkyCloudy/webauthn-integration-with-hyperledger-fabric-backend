package id.ac.pnb.siakad.fabric.domain.model;

import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FabricIdentity {
  private final UUID id;
  private final UUID userId;
  private final String enrollmentId;
  private final String organizationId;
  private final String x509Certificate;
  private final String encryptedPrivateKey;
  private final String encryptedDek;
  private final String webauthnCredentialId;
}
