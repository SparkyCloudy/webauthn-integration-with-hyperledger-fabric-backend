package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.application.port.AuthUserRepositoryPort;
import id.ac.pnb.siakad.user.infrastructure.entity.UserJpaEntity;
import id.ac.pnb.siakad.user.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthUserRepositoryAdapter implements AuthUserRepositoryPort {

  private final UserRepository userRepository;

  @Override
  public Optional<String> findUsernameByUserHandle(byte[] userHandle) {
    return userRepository.findByUserHandle(userHandle)
        .map(UserJpaEntity::getUsername);
  }

  @Override
  public byte[] findUserHandleByUsername(String username) {
    return userRepository.findByUsername(username)
        .map(UserJpaEntity::getUserHandle)
        .orElse(null);
  }
}
