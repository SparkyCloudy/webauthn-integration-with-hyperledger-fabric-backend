package id.ac.pnb.siakad.shared.infrastructure.entity;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "identity_audits")
@Getter
@Setter
@NoArgsConstructor
public class IdentityAuditJpaEntity extends AuditableEntity {

  @Id
  @UuidGenerator(style = UuidGenerator.Style.TIME)
  @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false)
  private UUID id;

  @Column(name = "actor_user_id", columnDefinition = "BINARY(16)")
  private UUID actorUserId;

  @Column(name = "email", length = 255)
  private String email;

  @Column(name = "target_email", length = 255)
  private String targetEmail;

  @Column(name = "target_role", length = 32)
  private String targetRole;

  @Column(name = "action", nullable = false, length = 64)
  private String action;

  @Column(name = "status", nullable = false, length = 32)
  private String status;

  @Column(name = "attempt_count")
  private Integer attemptCount;

  @Column(name = "tx_reference", length = 128)
  private String txReference;
}
