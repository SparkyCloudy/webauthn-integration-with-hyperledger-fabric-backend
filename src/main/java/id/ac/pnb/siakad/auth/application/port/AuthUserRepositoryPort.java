package id.ac.pnb.siakad.auth.application.port;

import java.util.Optional;

import id.ac.pnb.siakad.auth.domain.UserProfile;

public interface AuthUserRepositoryPort {
  Optional<String> findUsernameByUserHandle(byte[] userHandle);

  byte[] findUserHandleByUsername(String username);

  UserProfile ensureUserExists(String email, String name, String picture);
}
