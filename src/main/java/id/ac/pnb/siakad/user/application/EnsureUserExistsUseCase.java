package id.ac.pnb.siakad.user.application;

import id.ac.pnb.siakad.user.application.port.UserRepositoryPort;
import id.ac.pnb.siakad.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnsureUserExistsUseCase {

  private final UserRepositoryPort userRepositoryPort;
  private static final SecureRandom secureRandom = new SecureRandom();

  public User execute(String email, String displayName) {
    Optional<User> optionalUser = userRepositoryPort.findByUsername(email);
    if (optionalUser.isPresent()) {
      return optionalUser.get();
    }

    byte[] userHandle = new byte[32];
    secureRandom.nextBytes(userHandle);

    User newUser = User.create(email, displayName != null ? displayName : email, userHandle);
    return userRepositoryPort.save(newUser);
  }
}