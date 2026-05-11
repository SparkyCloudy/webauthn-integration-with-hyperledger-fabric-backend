package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.Optional;
import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.application.port.AuthUserRepositoryPort;
import id.ac.pnb.siakad.auth.domain.UserProfile;
import id.ac.pnb.siakad.user.infrastructure.entity.UserJpaEntity;
import id.ac.pnb.siakad.user.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthUserRepositoryAdapter implements AuthUserRepositoryPort {

  private final UserRepository userRepository;
  private final SecureRandom secureRandom = new SecureRandom();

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

  @Override
  public UserProfile ensureUserExists(String email, String name, String picture) {
    UserJpaEntity user = userRepository.findByUsername(email).orElseGet(() -> {
      UserJpaEntity newUser = new UserJpaEntity();
      newUser.setUsername(email);
      newUser.setDisplayName(name);
      newUser.setPicture(picture);

      byte[] userHandle = new byte[64];
      secureRandom.nextBytes(userHandle);
      newUser.setUserHandle(userHandle);

      return userRepository.save(newUser);
    });

    String userHandleStr = user.getUserHandle() != null
        ? Base64.getUrlEncoder().withoutPadding().encodeToString(user.getUserHandle())
        : null;
    return new UserProfile(user.getId(), userHandleStr, user.getDisplayName(), user.getUsername(), user.getPicture());
  }
}
