package id.ac.pnb.siakad.auth.infrastructure.webauthn;

import java.util.Optional;

import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.stereotype.Repository;

import id.ac.pnb.siakad.user.infrastructure.entity.UserJpaEntity;
import id.ac.pnb.siakad.user.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JpaPublicKeyCredentialUserEntityRepository implements PublicKeyCredentialUserEntityRepository {

  private final UserRepository userRepository;

  @Override
  public PublicKeyCredentialUserEntity findById(Bytes id) {
    return userRepository.findByUserHandle(id.getBytes())
        .map(this::toEntity)
        .orElse(null);
  }

  @Override
  public PublicKeyCredentialUserEntity findByUsername(String username) {
    return userRepository.findByUsername(username)
        .map(this::toEntity)
        .orElse(null);
  }

  @Override
  public void save(PublicKeyCredentialUserEntity userEntity) {
    Optional<UserJpaEntity> existing = userRepository.findByUserHandle(userEntity.getId().getBytes());
    if (existing.isEmpty()) {
      UserJpaEntity user = new UserJpaEntity();
      user.setUserHandle(userEntity.getId().getBytes());
      user.setUsername(userEntity.getName());
      user.setDisplayName(userEntity.getDisplayName());
      userRepository.save(user);
    } else {
      UserJpaEntity user = existing.get();
      user.setUsername(userEntity.getName());
      user.setDisplayName(userEntity.getDisplayName());
      userRepository.save(user);
    }
  }

  @Override
  public void delete(Bytes id) {
    userRepository.findByUserHandle(id.getBytes()).ifPresent(userRepository::delete);
  }

  private PublicKeyCredentialUserEntity toEntity(UserJpaEntity user) {
    return ImmutablePublicKeyCredentialUserEntity.builder()
        .id(new Bytes(user.getUserHandle()))
        .name(user.getUsername())
        .displayName(user.getDisplayName())
        .build();
  }
}
