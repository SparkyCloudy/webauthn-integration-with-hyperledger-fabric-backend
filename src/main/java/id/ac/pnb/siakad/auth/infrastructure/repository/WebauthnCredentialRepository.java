package id.ac.pnb.siakad.auth.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import id.ac.pnb.siakad.auth.infrastructure.entity.WebauthnCredentialJpaEntity;

public interface WebauthnCredentialRepository extends JpaRepository<WebauthnCredentialJpaEntity, UUID> {
  Optional<WebauthnCredentialJpaEntity> findByCredentialId(byte[] credentialId);

  List<WebauthnCredentialJpaEntity> findByUserId(UUID userId);

  void deleteByCredentialId(byte[] credentialId);
}
