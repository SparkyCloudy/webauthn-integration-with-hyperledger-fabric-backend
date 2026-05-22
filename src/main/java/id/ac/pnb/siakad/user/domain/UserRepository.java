package id.ac.pnb.siakad.user.domain;

import java.util.UUID;

public interface UserRepository {

  void save(User user);

  User findById(UUID id);
}
