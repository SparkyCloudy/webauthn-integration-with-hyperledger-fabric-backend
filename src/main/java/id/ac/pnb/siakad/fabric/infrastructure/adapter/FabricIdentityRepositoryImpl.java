package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.fabric.domain.FabricIdentityRepository;
import id.ac.pnb.siakad.fabric.domain.model.FabricIdentity;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricIdentityJpaRepository;
import id.ac.pnb.siakad.fabric.infrastructure.mapper.FabricDomainMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FabricIdentityRepositoryImpl implements FabricIdentityRepository {

  private final FabricIdentityJpaRepository jpaRepository;
  private final FabricDomainMapper mapper;

  @Override
  public void save(FabricIdentity identity) {
    var jpaEntity = mapper.toJpa(identity);
    jpaRepository.save(jpaEntity);
  }

  @Override
  public Optional<FabricIdentity> findByUserId(UUID userId) {
    return jpaRepository.findByUserId(userId).map(mapper::toDomain);
  }

  @Override
  public Optional<FabricIdentity> findByEnrollmentId(String enrollmentId) {
    return jpaRepository.findByEnrollmentId(enrollmentId).map(mapper::toDomain);
  }
}
