package id.ac.pnb.siakad.auth.infrastructure.database;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_credentials")
@Getter
@Setter
@NoArgsConstructor
public class UserCredentialJpaEntity {

  @Id
  @Column(name = "credential_id", nullable = false, length = 255)
  private String credentialId;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "public_key", nullable = false, columnDefinition = "TEXT")
  private String publicKey;

  @Column(name = "label", length = 255)
  private String label;

  @Column(name = "signature_count", nullable = false)
  private Integer signatureCount = 0;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  @Column(name = "last_used")
  private Instant lastUsed;

  @Column(name = "transports", length = 255)
  private String transports;

  @Column(name = "backup_eligible", nullable = false)
  private Boolean backupEligible = false;

  @Column(name = "backup_state", nullable = false)
  private Boolean backupState = false;

  @Column(name = "uv_initialized", nullable = false)
  private Boolean uvInitialized = false;

  @Column(name = "attestation_object", columnDefinition = "TEXT")
  private String attestationObject;

  @Column(name = "attestation_client_data_json", columnDefinition = "TEXT")
  private String attestationClientDataJson;
}
