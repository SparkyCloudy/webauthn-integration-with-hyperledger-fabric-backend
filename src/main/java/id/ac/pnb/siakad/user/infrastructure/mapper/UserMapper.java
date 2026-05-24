package id.ac.pnb.siakad.user.infrastructure.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.domain.User;
import id.ac.pnb.siakad.user.domain.UserDisplayName;
import id.ac.pnb.siakad.user.domain.UserEmail;
import id.ac.pnb.siakad.user.infrastructure.database.UserJpaEntity;

@Mapper(componentModel = "spring")
public abstract class UserMapper {

  public abstract UserJpaEntity toJpa(User model);

  public abstract User toDomain(UserJpaEntity entity);

  public abstract List<User> toDomain(List<UserJpaEntity> entities);

  public abstract UserProfile toProfile(UserJpaEntity entity);

  public abstract List<UserProfile> toProfile(List<UserJpaEntity> entities);

  protected String map(UserEmail email) {
    return email != null ? email.value() : null;
  }

  protected UserEmail mapEmail(String email) {
    return email != null ? new UserEmail(email) : null;
  }

  protected String map(UserDisplayName displayName) {
    return displayName != null ? displayName.value() : null;
  }

  protected UserDisplayName mapDisplayName(String displayName) {
    return displayName != null ? new UserDisplayName(displayName) : null;
  }
}
