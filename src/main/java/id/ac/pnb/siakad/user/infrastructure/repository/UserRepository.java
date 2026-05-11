package id.ac.pnb.siakad.user.infrastructure.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import id.ac.pnb.siakad.user.infrastructure.entity.UserJpaEntity;

@Repository
public interface UserRepository extends JpaRepository<UserJpaEntity, UUID> {
  Optional<UserJpaEntity> findByUsername(String username);

  Optional<UserJpaEntity> findByUserHandle(byte[] userHandle);
}
