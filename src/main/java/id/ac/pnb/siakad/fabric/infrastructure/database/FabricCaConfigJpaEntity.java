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
@Table(name = "fabric_ca_configurations")
@Getter
@Setter
@NoArgsConstructor
public class FabricCaConfigJpaEntity extends AuditableEntity {

  @Id
  @UuidGenerator(style = Style.TIME)
  @Column(name = "id", updatable = false)
  private UUID id;

  @Column(name = "organization_id", nullable = false, unique = true, length = 64)
  private String organizationId;

  @Column(name = "ca_url", nullable = false, length = 255)
  private String caUrl;

  @Column(name = "ca_name", nullable = false, length = 64)
  private String caName;

  @Column(name = "registrar_id", nullable = false, length = 64)
  private String registrarId;

  @Column(name = "registrar_secret_encrypted", nullable = false, length = 512)
  private String registrarSecretEncrypted;

  @Column(name = "tls_ca_chain_pem", columnDefinition = "TEXT")
  private String tlsCaChainPem;
}
