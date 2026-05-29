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
@Table(name = "fabric_registrations")
@Getter
@Setter
@NoArgsConstructor
public class FabricRegistrationJpaEntity extends AuditableEntity {

  @Id
  @UuidGenerator(style = Style.TIME)
  @Column(name = "id", updatable = false)
  private UUID id;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "enrollment_id", nullable = false, unique = true, length = 64)
  private String enrollmentId;

  @Column(name = "enrollment_secret_encrypted", length = 512)
  private String enrollmentSecretEncrypted;

  @Column(name = "ca_config_id", nullable = false)
  private UUID caConfigId;

  @Column(name = "role", nullable = false, length = 32)
  private String role;

  @Column(name = "status", nullable = false, length = 32)
  private String status;

  @Column(name = "email_retry_count", nullable = false)
  private int emailRetryCount = 0;
}
