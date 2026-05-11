package id.ac.pnb.siakad.user.infrastructure.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import id.ac.pnb.siakad.shared.infrastructure.entity.AuditableEntity;
import id.ac.pnb.siakad.wallet.infrastructure.entity.FabricWalletBackupJpaEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_users")
@Getter
@Setter
@NoArgsConstructor
public class UserJpaEntity extends AuditableEntity {

  @Id
  @UuidGenerator(style = UuidGenerator.Style.TIME)
  @Column(name = "id", columnDefinition = "BINARY(16)", updatable = false)
  private UUID id;

  @Column(name = "username", nullable = false, unique = true, length = 64)
  private String username;

  @Column(name = "display_name", nullable = false, length = 128)
  private String displayName;

  @Column(name = "user_handle", nullable = false, unique = true, length = 64)
  private byte[] userHandle;

  @Column(name = "picture", length = 512)
  private String picture;

  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<FabricWalletBackupJpaEntity> walletBackups = new ArrayList<>();

  public void addWalletBackup(FabricWalletBackupJpaEntity backup) {
    walletBackups.add(backup);
    backup.setUser(this);
  }

  public void removeWalletBackup(FabricWalletBackupJpaEntity backup) {
    walletBackups.remove(backup);
    backup.setUser(null);
  }
}
