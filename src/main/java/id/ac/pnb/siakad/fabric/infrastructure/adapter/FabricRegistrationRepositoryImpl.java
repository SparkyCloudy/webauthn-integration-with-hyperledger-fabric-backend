package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricCaConfigJpaRepository;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricRegistrationJpaRepository;
import id.ac.pnb.siakad.fabric.infrastructure.mapper.FabricDomainMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FabricRegistrationRepositoryImpl implements FabricRegistrationRepository {

  private final FabricRegistrationJpaRepository registrationJpaRepository;
  private final FabricCaConfigJpaRepository caConfigJpaRepository;
  private final FabricDomainMapper mapper;

  @Override
  public void save(FabricRegistration registration) {
    var jpaEntity = mapper.toJpa(registration);
    registrationJpaRepository.save(jpaEntity);
  }

  @Override
  public Optional<FabricRegistration> findById(UUID id) {
    return registrationJpaRepository.findById(id).map(mapper::toDomain);
  }

  @Override
  public Optional<FabricRegistration> findByEnrollmentId(String enrollmentId) {
    return registrationJpaRepository.findByEnrollmentId(enrollmentId).map(mapper::toDomain);
  }

  @Override
  public Optional<FabricRegistration> findByUserId(UUID userId) {
    return registrationJpaRepository.findByUserId(userId).map(mapper::toDomain);
  }

  @Override
  public void saveCaConfig(FabricCaConfig caConfig) {
    var jpaEntity = mapper.toJpa(caConfig);
    caConfigJpaRepository.save(jpaEntity);
  }

  @Override
  public Optional<FabricCaConfig> findCaConfigByOrganizationId(String organizationId) {
    return caConfigJpaRepository.findByOrganizationId(organizationId).map(mapper::toDomain);
  }

  @Override
  public Optional<FabricCaConfig> findCaConfigById(UUID caConfigId) {
    return caConfigJpaRepository.findById(caConfigId).map(mapper::toDomain);
  }
}
