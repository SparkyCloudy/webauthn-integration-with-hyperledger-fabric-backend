package id.ac.pnb.siakad.auth.infrastructure.database;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCredentialJpaRepository extends JpaRepository<UserCredentialJpaEntity, String> {
  List<UserCredentialJpaEntity> findByUserId(UUID userId);
}
