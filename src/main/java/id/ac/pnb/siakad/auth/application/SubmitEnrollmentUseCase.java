// package id.ac.pnb.siakad.auth.application;
//
// import java.nio.charset.StandardCharsets;
// import java.security.MessageDigest;
// import java.security.NoSuchAlgorithmException;
// import java.security.SecureRandom;
// import java.time.Instant;
// import java.time.temporal.ChronoUnit;
// import java.util.Base64;
// import java.util.UUID;
//
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;
//
// import id.ac.pnb.siakad.auth.application.command.SubmitEnrollmentCommand;
// import id.ac.pnb.siakad.auth.application.command.SubmitEnrollmentResult;
// import
// id.ac.pnb.siakad.auth.application.port.WebauthnChallengeRepositoryPort;
// import id.ac.pnb.siakad.auth.domain.ChallengePurpose;
// import id.ac.pnb.siakad.auth.domain.aggregate.WebauthnChallenge;
// import id.ac.pnb.siakad.shared.application.exception.BadRequestException;
// import id.ac.pnb.siakad.shared.application.exception.ForbiddenException;
// import id.ac.pnb.siakad.user.application.port.UserRepositoryPort;
// import id.ac.pnb.siakad.user.domain.UserModel;
// import id.ac.pnb.siakad.shared.application.port.IdentityAuditPort;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
//
// @Service
// @RequiredArgsConstructor
// @Slf4j
// public class SubmitEnrollmentUseCase {
//
// private final UserRepositoryPort userRepositoryPort;
// private final WebauthnChallengeRepositoryPort challengeRepositoryPort;
// private final IdentityAuditPort identityAuditPort;
// private final SecureRandom secureRandom = new SecureRandom();
//
// @Transactional
// public SubmitEnrollmentResult execute(SubmitEnrollmentCommand command) {
// String txReference = UUID.randomUUID().toString();
//
// UserModel user =
// userRepositoryPort.findById(UUID.fromString(command.userId()))
// .orElseThrow(() -> new ForbiddenException("User not found"));
//
// if ("invalidated".equals(user.getEnrollmentStatus())) {
// identityAuditPort.record(command.userId(), user.getEmail(), user.getEmail(),
// user.getRole(),
// "enrollment_submit", "invalidated", user.getEnrollmentAttemptCount(),
// txReference);
// throw new ForbiddenException("Enrollment invalidated. Please contact
// administrator.");
// }
//
// if (!"pending_enrollment".equals(user.getEnrollmentStatus())
// && !"pending_webauthn".equals(user.getEnrollmentStatus())) {
// identityAuditPort.record(command.userId(), user.getEmail(), user.getEmail(),
// user.getRole(),
// "enrollment_submit", "bad_status", user.getEnrollmentAttemptCount(),
// txReference);
// throw new BadRequestException("User is not in pending enrollment state");
// }
//
// if (!command.enrollmentId().equals(user.getEnrollmentId())) {
// user.registerEnrollmentAttemptFailure(5, Instant.now());
// userRepositoryPort.save(user);
// identityAuditPort.record(command.userId(), user.getEmail(), user.getEmail(),
// user.getRole(),
// "enrollment_submit", "id_mismatch", user.getEnrollmentAttemptCount(),
// txReference);
// throw new ForbiddenException("Invalid enrollment credentials");
// }
//
// String hashedSecret = hashEnrollmentSecret(command.enrollmentSecret());
// if (!hashedSecret.equals(user.getEnrollmentSecretHash())) {
// user.registerEnrollmentAttemptFailure(5, Instant.now());
// userRepositoryPort.save(user);
// identityAuditPort.record(command.userId(), user.getEmail(), user.getEmail(),
// user.getRole(),
// "enrollment_submit", "secret_mismatch", user.getEnrollmentAttemptCount(),
// txReference);
// throw new ForbiddenException("Invalid enrollment credentials");
// }
//
// user.markEnrollmentAccepted();
// userRepositoryPort.save(user);
//
// byte[] challengeBytes = new byte[32];
// secureRandom.nextBytes(challengeBytes);
//
// WebauthnChallenge challenge = WebauthnChallenge.builder()
// .challenge(challengeBytes)
// .purpose(ChallengePurpose.REGISTRATION)
// .userHandle(user.getUserHandle())
// .expiresAt(Instant.now().plus(15, ChronoUnit.MINUTES))
// .build();
//
// WebauthnChallenge savedChallenge = challengeRepositoryPort.save(challenge);
//
// identityAuditPort.record(command.userId(), user.getEmail(), user.getEmail(),
// user.getRole(),
// "enrollment_submit", "success", user.getEnrollmentAttemptCount(),
// txReference);
//
// return new SubmitEnrollmentResult(savedChallenge.getId().toString());
// }
//
// private String hashEnrollmentSecret(String enrollmentSecret) {
// try {
// MessageDigest digest = MessageDigest.getInstance("SHA-256");
// byte[] hashed =
// digest.digest(enrollmentSecret.getBytes(StandardCharsets.UTF_8));
// return Base64.getEncoder().encodeToString(hashed);
// } catch (NoSuchAlgorithmException exception) {
// throw new IllegalStateException("SHA-256 algorithm is not available",
// exception);
// }
// }
// }
