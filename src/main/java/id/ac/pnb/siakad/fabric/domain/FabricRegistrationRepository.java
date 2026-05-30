package id.ac.pnb.siakad.fabric.domain;

import java.util.Optional;
import java.util.UUID;

import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;

public interface FabricRegistrationRepository {
  void save(FabricRegistration registration);

  Optional<FabricRegistration> findById(UUID id);

  Optional<FabricRegistration> findByEnrollmentId(String enrollmentId);

  Optional<FabricRegistration> findByUserId(UUID userId);

  void saveCaConfig(FabricCaConfig caConfig);

  Optional<FabricCaConfig> findCaConfigByOrganizationId(String organizationId);

  Optional<FabricCaConfig> findCaConfigById(UUID caConfigId);
}
