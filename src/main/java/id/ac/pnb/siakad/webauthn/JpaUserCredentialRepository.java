package id.ac.pnb.siakad.webauthn;

import id.ac.pnb.siakad.entities.User;
import id.ac.pnb.siakad.entities.WebauthnCredential;
import id.ac.pnb.siakad.repository.UserRepository;
import id.ac.pnb.siakad.repository.WebauthnCredentialRepository;
import org.springframework.security.web.webauthn.api.AuthenticatorTransport;
import org.springframework.security.web.webauthn.api.Bytes;
import org.springframework.security.web.webauthn.api.CredentialRecord;
import org.springframework.security.web.webauthn.api.ImmutableCredentialRecord;
import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCose;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialType;
import org.springframework.security.web.webauthn.management.UserCredentialRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class JpaUserCredentialRepository implements UserCredentialRepository {

  private final WebauthnCredentialRepository credentialRepository;
  private final UserRepository userRepository;

  public JpaUserCredentialRepository(WebauthnCredentialRepository credentialRepository, UserRepository userRepository) {
    this.credentialRepository = credentialRepository;
    this.userRepository = userRepository;
  }

  @Override
  public void delete(Bytes credentialId) {
    credentialRepository.findByCredentialId(credentialId.getBytes())
        .ifPresent(credentialRepository::delete);
  }

  @Override
  public void save(CredentialRecord credentialRecord) {
    WebauthnCredential credential = credentialRepository
        .findByCredentialId(credentialRecord.getCredentialId().getBytes())
        .orElseGet(WebauthnCredential::new);

    credential.setCredentialId(credentialRecord.getCredentialId().getBytes());
    credential.setPublicKeyCose(credentialRecord.getPublicKey().getBytes());
    credential.setSignCount(credentialRecord.getSignatureCount());
    credential.setUvInitialized(credentialRecord.isUvInitialized());
    credential.setBackedUp(credentialRecord.isBackupState()); // mapping backup state to backedUp
    credential.setLabel(credentialRecord.getLabel());
    credential.setLastUsedAt(credentialRecord.getLastUsed());

    if (credentialRecord.getTransports() != null && !credentialRecord.getTransports().isEmpty()) {
      credential.setTransports(credentialRecord.getTransports().stream()
          .map(AuthenticatorTransport::getValue)
          .collect(Collectors.joining(",")));
    } else {
      credential.setTransports(null);
    }

    if (credential.getUser() == null) {
      User user = userRepository.findByUserHandle(credentialRecord.getUserEntityUserId().getBytes())
          .orElseThrow(() -> new IllegalArgumentException("User not found"));
      credential.setUser(user);
    }

    credentialRepository.save(credential);
  }

  @Override
  public CredentialRecord findByCredentialId(Bytes credentialId) {
    return credentialRepository.findByCredentialId(credentialId.getBytes())
        .map(this::toRecord)
        .orElse(null);
  }

  @Override
  public List<CredentialRecord> findByUserId(Bytes userId) {
    return userRepository.findByUserHandle(userId.getBytes())
        .map(user -> credentialRepository.findByUserId(user.getId()).stream()
            .map(this::toRecord)
            .collect(Collectors.toList()))
        .orElse(List.of());
  }

  private CredentialRecord toRecord(WebauthnCredential credential) {
    ImmutableCredentialRecord.ImmutableCredentialRecordBuilder builder = ImmutableCredentialRecord.builder()
        .credentialType(PublicKeyCredentialType.PUBLIC_KEY)
        .credentialId(new Bytes(credential.getCredentialId()))
        .publicKey(new ImmutablePublicKeyCose(credential.getPublicKeyCose()))
        .signatureCount(credential.getSignCount())
        .uvInitialized(credential.isUvInitialized())
        .backupEligible(credential.isBackedUp()) // simplification
        .backupState(credential.isBackedUp())
        .userEntityUserId(new Bytes(credential.getUser().getUserHandle()))
        .label(credential.getLabel())
        .created(credential.getCreatedAt() != null ? credential.getCreatedAt() : java.time.Instant.now())
        .lastUsed(credential.getLastUsedAt());

    if (credential.getTransports() != null && !credential.getTransports().isEmpty()) {
      Set<AuthenticatorTransport> transports = Arrays.stream(credential.getTransports().split(","))
          .map(AuthenticatorTransport::valueOf)
          .collect(Collectors.toSet());
      builder.transports(transports);
    }

    return builder.build();
  }
}
