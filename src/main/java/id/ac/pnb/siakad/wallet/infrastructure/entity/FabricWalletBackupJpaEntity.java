package id.ac.pnb.siakad.wallet.infrastructure.entity;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import id.ac.pnb.siakad.shared.infrastructure.entity.AuditableEntity;
import id.ac.pnb.siakad.user.infrastructure.database.UserJpaEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fabric_wallet_backups")
@Getter
@Setter
@NoArgsConstructor
public class FabricWalletBackupJpaEntity extends AuditableEntity {

  @Id
  @UuidGenerator(style = UuidGenerator.Style.TIME)
  @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "app_user_id", nullable = false)
  private UserJpaEntity user;

  @Column(name = "credential_id", nullable = false, length = 255)
  private String credentialId;

  @Column(name = "enc_priv_key", nullable = false, columnDefinition = "TEXT")
  private String encPrivKey;

  @Column(name = "iv", nullable = false, length = 255)
  private String iv;

  @Column(name = "cert", nullable = false, columnDefinition = "TEXT")
  private String cert;
}
