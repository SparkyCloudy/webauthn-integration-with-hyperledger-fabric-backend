package id.ac.pnb.siakad.fabric.infrastructure.mapper;

import org.mapstruct.Mapper;

import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricIdentity;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricCaConfigJpaEntity;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricIdentityJpaEntity;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricRegistrationJpaEntity;
import id.ac.pnb.siakad.fabric.infrastructure.database.OutboxJpaEntity;

@Mapper(componentModel = "spring")
public interface FabricDomainMapper {

  FabricCaConfig toDomain(FabricCaConfigJpaEntity entity);
  FabricCaConfigJpaEntity toJpa(FabricCaConfig domain);

  FabricRegistration toDomain(FabricRegistrationJpaEntity entity);
  FabricRegistrationJpaEntity toJpa(FabricRegistration domain);

  FabricIdentity toDomain(FabricIdentityJpaEntity entity);
  FabricIdentityJpaEntity toJpa(FabricIdentity domain);

  OutboxMessage toDomain(OutboxJpaEntity entity);
  OutboxJpaEntity toJpa(OutboxMessage domain);
}
