package id.ac.pnb.siakad.auth.application.port;

import java.util.Optional;

public interface AuthUserRepositoryPort {
  Optional<String> findUsernameByUserHandle(byte[] userHandle);

  byte[] findUserHandleByUsername(String username);
}
