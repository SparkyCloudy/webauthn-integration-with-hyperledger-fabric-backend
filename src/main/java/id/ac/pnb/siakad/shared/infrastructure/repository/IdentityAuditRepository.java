package id.ac.pnb.siakad.shared.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import id.ac.pnb.siakad.shared.infrastructure.entity.IdentityAuditJpaEntity;

@Repository
public interface IdentityAuditRepository extends JpaRepository<IdentityAuditJpaEntity, UUID> {
}
