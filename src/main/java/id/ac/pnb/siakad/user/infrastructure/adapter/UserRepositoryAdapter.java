package id.ac.pnb.siakad.user.infrastructure.adapter;

import id.ac.pnb.siakad.user.application.port.UserRepositoryPort;
import id.ac.pnb.siakad.user.infrastructure.repository.UserRepository;
import id.ac.pnb.siakad.user.domain.User;
import id.ac.pnb.siakad.user.infrastructure.entity.UserJpaEntity;
import id.ac.pnb.siakad.wallet.domain.FabricWalletBackup;
import id.ac.pnb.siakad.wallet.infrastructure.entity.FabricWalletBackupJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

  private final UserRepository userRepository;

  @Override
  public Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username)
        .map(this::toDomain);
  }

  @Override
  public User save(User user) {
    UserJpaEntity entity = toEntity(user);
    UserJpaEntity saved = userRepository.save(entity);
    return toDomain(saved);
  }

  private User toDomain(UserJpaEntity entity) {
    return User.reconstruct(
        entity.getId(),
        entity.getUsername(),
        entity.getDisplayName(),
        entity.getUserHandle(),
        entity.getWalletBackups().stream().map(backup -> new FabricWalletBackup(
            backup.getId(),
            backup.getCredentialId(),
            backup.getEncPrivKey(),
            backup.getIv(),
            backup.getCert())).collect(Collectors.toList()));
  }

  private UserJpaEntity toEntity(User domain) {
    UserJpaEntity entity = new UserJpaEntity();
    if (domain.getId() != null) {
      entity.setId(domain.getId());
    }
    entity.setUsername(domain.getUsername());
    entity.setDisplayName(domain.getDisplayName());
    entity.setUserHandle(domain.getUserHandle());

    domain.getWalletBackups().forEach(domainBackup -> {
      FabricWalletBackupJpaEntity backupEntity = new FabricWalletBackupJpaEntity();
      backupEntity.setId(domainBackup.getId());
      backupEntity.setCredentialId(domainBackup.getCredentialId());
      backupEntity.setEncPrivKey(domainBackup.getEncPrivKey());
      backupEntity.setIv(domainBackup.getIv());
      backupEntity.setCert(domainBackup.getCert());
      entity.addWalletBackup(backupEntity);
    });

    return entity;
  }
}
