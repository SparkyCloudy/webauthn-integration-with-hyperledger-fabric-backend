package id.ac.pnb.siakad.user.application.port;

import java.util.Optional;

import id.ac.pnb.siakad.user.domain.User;

public interface UserRepositoryPort {
  Optional<User> findByUsername(String username);

  User save(User user);
}
