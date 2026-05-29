package id.ac.pnb.siakad.fabric.domain;

import java.util.Optional;
import java.util.UUID;

import id.ac.pnb.siakad.fabric.domain.model.FabricIdentity;

public interface FabricIdentityRepository {
  void save(FabricIdentity identity);
  Optional<FabricIdentity> findByUserId(UUID userId);
  Optional<FabricIdentity> findByEnrollmentId(String enrollmentId);
}
