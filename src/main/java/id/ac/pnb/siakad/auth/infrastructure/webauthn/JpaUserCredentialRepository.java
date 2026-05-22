// package id.ac.pnb.siakad.auth.infrastructure.webauthn;
//
// import java.util.Arrays;
// import java.util.List;
// import java.util.Set;
// import java.util.stream.Collectors;
//
// import org.springframework.security.web.webauthn.api.AuthenticatorTransport;
// import org.springframework.security.web.webauthn.api.Bytes;
// import org.springframework.security.web.webauthn.api.CredentialRecord;
// import
// org.springframework.security.web.webauthn.api.ImmutableCredentialRecord;
// import org.springframework.security.web.webauthn.api.ImmutablePublicKeyCose;
// import org.springframework.security.web.webauthn.api.PublicKeyCredentialType;
// import
// org.springframework.security.web.webauthn.management.UserCredentialRepository;
// import org.springframework.stereotype.Repository;
//
// import
// id.ac.pnb.siakad.auth.infrastructure.entity.WebauthnCredentialJpaEntity;
// import
// id.ac.pnb.siakad.auth.infrastructure.repository.WebauthnCredentialRepository;
// import id.ac.pnb.siakad.user.infrastructure.database.UserJpaEntity;
// import id.ac.pnb.siakad.user.infrastructure.database.UserJpaRepository;
// import lombok.RequiredArgsConstructor;
//
// @Repository
// @RequiredArgsConstructor
// public class JpaUserCredentialRepository implements UserCredentialRepository
// {
//
// private final WebauthnCredentialRepository credentialRepository;
// private final UserJpaRepository userRepository;
//
// @Override
// public void delete(Bytes credentialId) {
// credentialRepository.findByCredentialId(credentialId.getBytes())
// .ifPresent(credentialRepository::delete);
// }
//
// @Override
// public void save(CredentialRecord credentialRecord) {
// WebauthnCredentialJpaEntity credential = credentialRepository
// .findByCredentialId(credentialRecord.getCredentialId().getBytes())
// .orElseGet(WebauthnCredentialJpaEntity::new);
//
// credential.setCredentialId(credentialRecord.getCredentialId().getBytes());
// credential.setPublicKeyCose(credentialRecord.getPublicKey().getBytes());
// credential.setSignCount(credentialRecord.getSignatureCount());
// credential.setUvInitialized(credentialRecord.isUvInitialized());
// credential.setBackedUp(credentialRecord.isBackupState()); // mapping backup
// state to backedUp
// credential.setLabel(credentialRecord.getLabel());
// credential.setLastUsedAt(credentialRecord.getLastUsed());
//
// if (credentialRecord.getTransports() != null &&
// !credentialRecord.getTransports().isEmpty()) {
// credential.setTransports(credentialRecord.getTransports().stream()
// .map(AuthenticatorTransport::getValue)
// .collect(Collectors.joining(",")));
// } else {
// credential.setTransports(null);
// }
//
// if (credential.getUser() == null) {
// UserJpaEntity user =
// userRepository.findByUserHandle(credentialRecord.getUserEntityUserId().getBytes())
// .orElseThrow(() -> new IllegalArgumentException("UserJpaEntity not found"));
// credential.setUser(user);
// }
//
// // TODO: this should be handled using event driven approach, not here
// // Mark enrollment as completed if pending
// // UserJpaEntity user = credential.getUser();
// // if (user != null && "pending_webauthn".equals(user.getEnrollmentStatus()))
// {
// // user.setEnrollmentStatus("enrolled");
// // user.setEnrollmentAttemptCount(0);
// // user.setEnrollmentInvalidatedAt(null);
// // user.setEnrollmentSecretHash(null);
// // user.setEnrollmentId(null);
// // user.setEnrolled(true);
// // userRepository.save(user);
// // }
// //
// // credentialRepository.save(credential);
// }
//
// @Override
// public CredentialRecord findByCredentialId(Bytes credentialId) {
// return credentialRepository.findByCredentialId(credentialId.getBytes())
// .map(this::toRecord)
// .orElse(null);
// }
//
// @Override
// public List<CredentialRecord> findByUserId(Bytes userId) {
// return userRepository.findByUserHandle(userId.getBytes())
// .map(user -> credentialRepository.findByUserId(user.getId()).stream()
// .map(this::toRecord)
// .collect(Collectors.toList()))
// .orElse(List.of());
// }
//
// private CredentialRecord toRecord(WebauthnCredentialJpaEntity credential) {
// ImmutableCredentialRecord.ImmutableCredentialRecordBuilder builder =
// ImmutableCredentialRecord.builder()
// .credentialType(PublicKeyCredentialType.PUBLIC_KEY)
// .credentialId(new Bytes(credential.getCredentialId()))
// .publicKey(new ImmutablePublicKeyCose(credential.getPublicKeyCose()))
// .signatureCount(credential.getSignCount())
// .uvInitialized(credential.isUvInitialized())
// .backupEligible(credential.isBackedUp()) // simplification
// .backupState(credential.isBackedUp())
// .userEntityUserId(new Bytes(credential.getUser().getUserHandle().getBytes()))
// .label(credential.getLabel())
// .created(credential.getCreatedAt() != null ? credential.getCreatedAt() :
// java.time.Instant.now())
// .lastUsed(credential.getLastUsedAt());
//
// if (credential.getTransports() != null &&
// !credential.getTransports().isEmpty()) {
// Set<AuthenticatorTransport> transports =
// Arrays.stream(credential.getTransports().split(","))
// .map(AuthenticatorTransport::valueOf)
// .collect(Collectors.toSet());
// builder.transports(transports);
// }
//
// return builder.build();
// }
// }
