package id.ac.pnb.siakad.fabric.infrastructure.database;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FabricRegistrationJpaRepository extends JpaRepository<FabricRegistrationJpaEntity, UUID> {
  Optional<FabricRegistrationJpaEntity> findByEnrollmentId(String enrollmentId);
  Optional<FabricRegistrationJpaEntity> findByUserId(UUID userId);
}
