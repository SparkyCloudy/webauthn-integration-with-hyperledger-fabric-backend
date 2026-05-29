package id.ac.pnb.siakad.fabric.infrastructure.database;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FabricIdentityJpaRepository extends JpaRepository<FabricIdentityJpaEntity, UUID> {
  Optional<FabricIdentityJpaEntity> findByUserId(UUID userId);
  Optional<FabricIdentityJpaEntity> findByEnrollmentId(String enrollmentId);
}
