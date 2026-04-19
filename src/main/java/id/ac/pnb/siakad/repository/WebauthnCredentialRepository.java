package id.ac.pnb.siakad.repository;

import id.ac.pnb.siakad.entities.WebauthnCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WebauthnCredentialRepository extends JpaRepository<WebauthnCredential, UUID> {
  Optional<WebauthnCredential> findByCredentialId(byte[] credentialId);

  List<WebauthnCredential> findByUserId(UUID userId);

  void deleteByCredentialId(byte[] credentialId);
}
