package id.ac.pnb.siakad.webauthn;

import id.ac.pnb.siakad.entities.User;
import id.ac.pnb.siakad.repository.UserRepository;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialUserEntity;
import org.springframework.security.web.webauthn.management.PublicKeyCredentialUserEntityRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaPublicKeyCredentialUserEntityRepository implements PublicKeyCredentialUserEntityRepository {

  private final UserRepository userRepository;

  public JpaPublicKeyCredentialUserEntityRepository(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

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
    Optional<User> existing = userRepository.findByUserHandle(userEntity.getId().getBytes());
    if (existing.isEmpty()) {
      User user = new User();
      user.setUserHandle(userEntity.getId().getBytes());
      user.setUsername(userEntity.getName());
      user.setDisplayName(userEntity.getDisplayName());
      userRepository.save(user);
    } else {
      User user = existing.get();
      user.setUsername(userEntity.getName());
      user.setDisplayName(userEntity.getDisplayName());
      userRepository.save(user);
    }
  }

  @Override
  public void delete(Bytes id) {
    userRepository.findByUserHandle(id.getBytes()).ifPresent(userRepository::delete);
  }

  private PublicKeyCredentialUserEntity toEntity(User user) {
    return ImmutablePublicKeyCredentialUserEntity.builder()
        .id(new Bytes(user.getUserHandle()))
        .name(user.getUsername())
        .displayName(user.getDisplayName())
        .build();
  }
}
