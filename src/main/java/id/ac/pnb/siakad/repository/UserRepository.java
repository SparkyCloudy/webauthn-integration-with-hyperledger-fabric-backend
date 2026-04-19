package id.ac.pnb.siakad.repository;

import id.ac.pnb.siakad.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
  Optional<User> findByUsername(String username);

  Optional<User> findByUserHandle(byte[] userHandle);
}
