package id.ac.pnb.siakad.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import id.ac.pnb.siakad.common.entity.AuditableEntity;
import id.ac.pnb.siakad.enums.ChallengePurpose;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "webauthn_challenges")
@Getter
@Setter
@NoArgsConstructor
public class WebauthnChallenge extends AuditableEntity {

  @Id
  @UuidGenerator(style = UuidGenerator.Style.TIME)
  @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false)
  private UUID id;

  @Column(name = "challenge", nullable = false, unique = true, length = 64)
  private byte[] challenge;

  @Enumerated(EnumType.STRING)
  @Column(name = "purpose", nullable = false, length = 32)
  private ChallengePurpose purpose;

  @Column(name = "user_handle", length = 64)
  private byte[] userHandle;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Column(name = "consumed_at")
  private Instant consumedAt;

  private boolean isExpired() {
    return Instant.now().isAfter(expiresAt);
  }

  private boolean isConsumed() {
    return consumedAt != null;
  }

  private boolean isValid() {
    return !isExpired() && !isConsumed();
  }

}
