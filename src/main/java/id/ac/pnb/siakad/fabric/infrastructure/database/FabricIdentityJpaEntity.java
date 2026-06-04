package id.ac.pnb.siakad.fabric.infrastructure.database;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

import id.ac.pnb.siakad.shared.infrastructure.database.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fabric_identities")
@Getter
@Setter
@NoArgsConstructor
public class FabricIdentityJpaEntity extends AuditableEntity {

  @Id
  @UuidGenerator(style = Style.TIME)
  @Column(name = "id", updatable = false)
  private UUID id;

  @Column(name = "user_id", nullable = false, unique = true)
  private UUID userId;

  @Column(name = "enrollment_id", nullable = false, unique = true, length = 64)
  private String enrollmentId;

  @Column(name = "organization_id", nullable = false, length = 64)
  private String organizationId;

  @Column(name = "x509_certificate", nullable = false, columnDefinition = "LONGTEXT")
  private String x509Certificate;

  @Column(name = "encrypted_private_key", nullable = false, columnDefinition = "LONGTEXT")
  private String encryptedPrivateKey;

  @Column(name = "encrypted_dek", nullable = false, columnDefinition = "TEXT")
  private String encryptedDek;

  // TODO: Future multi-device wallet support:
  // Currently, each Fabric identity is bound to a single WebAuthn credential ID.
  // To allow multiple passkeys to sign/decrypt the wallet, migrate this mapping
  // to a separate table (e.g. fabric_identity_credentials) linking multiple
  // encrypted DEKs (each encrypted with a different device's KEK) to their credential IDs.
  @Column(name = "webauthn_credential_id", nullable = false, length = 255)
  private String webauthnCredentialId;
}
