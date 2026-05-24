package id.ac.pnb.siakad.user.infrastructure.database;

import java.util.UUID;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

import com.webauthn4j.util.Base64UrlUtil;

import id.ac.pnb.siakad.shared.infrastructure.database.AuditableEntity;
import id.ac.pnb.siakad.user.domain.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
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
  @UuidGenerator(style = Style.TIME)
  @ColumnDefault("(uuid_to_bin(uuid(), 0))")
  @Column(name = "id", updatable = false)
  private UUID id;

  @Column(name = "email", nullable = false, unique = true, length = 64)
  private String email;

  @Column(name = "display_name", length = 128)
  private String displayName;

  @Column(name = "picture", length = 512)
  private String picture;

  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false, length = 32, columnDefinition = "ENUM('STUDENT', 'LECTURER', 'ADMIN')")
  private UserRole role = UserRole.STUDENT;

  public String getUserHandle() {
    return Base64UrlUtil.encodeToString(id.toString().getBytes());
  }
}
