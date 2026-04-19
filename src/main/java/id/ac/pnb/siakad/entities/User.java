package id.ac.pnb.siakad.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import id.ac.pnb.siakad.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_users")
@Getter
@Setter
@NoArgsConstructor
public class User extends AuditableEntity {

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

  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<WebauthnCredential> credentials = new ArrayList<>();

  public void addCredential(WebauthnCredential credential) {
    credentials.add(credential);
    credential.setUser(this);
  }

  public void removeCredential(WebauthnCredential credential) {
    credentials.remove(credential);
    credential.setUser(null);
  }
}
