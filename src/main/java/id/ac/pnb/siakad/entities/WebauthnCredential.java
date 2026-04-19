package id.ac.pnb.siakad.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import id.ac.pnb.siakad.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "webauthn_credentials")
@Getter
@Setter
@NoArgsConstructor
public class WebauthnCredential extends AuditableEntity {

  @Id
  @UuidGenerator(style = UuidGenerator.Style.TIME)
  @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "app_user_id", nullable = false)
  private User user;

  @Column(name = "credential_id", nullable = false, unique = true, length = 255)
  private byte[] credentialId;

  @Column(name = "public_key_cose", nullable = false, length = 1024)
  private byte[] publicKeyCose;

  @Column(name = "sign_count", nullable = false, columnDefinition = "BIGINT UNSIGNED NOT NULL DEFAULT 0")
  private long signCount;

  @Column(name = "aaguid", length = 16)
  private byte[] aaguid;

  @Column(name = "transports", length = 255)
  private String transports;

  @Column(name = "uv_initialized", nullable = false)
  private boolean uvInitialized;

  @Column(name = "backed_up", nullable = false)
  private boolean backedUp;

  @Column(name = "label", length = 128)
  private String label;

  @Column(name = "last_used_at")
  private Instant lastUsedAt;
}
