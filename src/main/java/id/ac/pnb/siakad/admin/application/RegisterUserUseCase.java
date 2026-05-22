// package id.ac.pnb.siakad.admin.application;
//
// import java.nio.charset.StandardCharsets;
// import java.security.MessageDigest;
// import java.security.NoSuchAlgorithmException;
// import java.security.SecureRandom;
// import java.util.Base64;
// import java.util.Locale;
// import java.util.Set;
// import java.util.UUID;
//
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;
//
// import id.ac.pnb.siakad.admin.application.port.EmailServicePort;
// import id.ac.pnb.siakad.admin.application.port.FabricCaGateway;
// import id.ac.pnb.siakad.shared.application.exception.BadRequestException;
// import id.ac.pnb.siakad.shared.application.exception.ConflictException;
// import id.ac.pnb.siakad.shared.application.port.IdentityAuditPort;
// import id.ac.pnb.siakad.user.application.port.UserRepositoryPort;
// // import id.ac.pnb.siakad.user.domain.UserModel;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
//
// // TODO: this should extracted to user module, admin module will be removed
// @Service
// @RequiredArgsConstructor
// @Slf4j
// public class RegisterUserUseCase {
//
// private static final int USER_HANDLE_BYTES = 64;
// private static final Set<String> ALLOWED_DOMAINS = Set.of("gmail.com",
// "pnb.ac.id");
// // TODO: use enum for role instead of string and move it to a shared package
// // since it is used in multiple modules
// private static final Set<String> ALLOWED_ROLES = Set.of("student",
// "lecturer", "admin");
//
// private final UserRepositoryPort userRepositoryPort;
// private final FabricCaGateway fabricCaGateway;
// private final EmailServicePort emailServicePort;
// private final IdentityAuditPort identityAuditPort;
// private final SecureRandom secureRandom = new SecureRandom();
//
// public record RegisterUserCommand(
// String actorUserId,
// String email,
// String role) {
// }
//
// public record RegisterUserResult(
// String status,
// String email,
// String role,
// String enrollmentId,
// String credentialDispatchStatus,
// String message) {
// }
//
// @Transactional
// public RegisterUserResult execute(RegisterUserCommand command) {
// String txReference = UUID.randomUUID().toString();
// String normalizedEmail = normalizeEmail(command.email());
// String normalizedRole = normalizeRole(command.role());
//
// validateAllowedEmailDomain(normalizedEmail);
// validateAllowedRole(normalizedRole);
//
// if (userRepositoryPort.findByUsername(normalizedEmail).isPresent()) {
// identityAuditPort.record(command.actorUserId(), normalizedEmail,
// normalizedEmail, normalizedRole,
// "admin_register_user", "conflict", 0, txReference);
// throw new ConflictException("User has already been registered");
// }
//
// byte[] userHandle = new byte[USER_HANDLE_BYTES];
// secureRandom.nextBytes(userHandle);
//
// String enrollmentId = "enroll-" + UUID.randomUUID().toString().replace("-",
// "").substring(0, 12);
// String enrollmentSecret = fabricCaGateway.registerUser(enrollmentId,
// normalizedRole);
// UserModel registeredUser = UserModel.createRegistered(
// normalizedEmail,
// normalizedRole,
// userHandle,
// enrollmentId,
// hashEnrollmentSecret(enrollmentSecret));
//
// String credentialDispatchStatus = sendEnrollmentCredentials(registeredUser,
// enrollmentSecret);
// userRepositoryPort.save(registeredUser);
//
// identityAuditPort.record(command.actorUserId(), normalizedEmail,
// normalizedEmail, normalizedRole,
// "admin_register_user", "success", 0, txReference);
//
// String message = "sent".equals(credentialDispatchStatus)
// ? "Identity created and credentials sent"
// : "Identity created and credentials pending dispatch";
//
// return new RegisterUserResult(
// "created",
// normalizedEmail,
// normalizedRole,
// enrollmentId,
// credentialDispatchStatus,
// message);
// }
//
// private String sendEnrollmentCredentials(UserModel registeredUser, String
// enrollmentSecret) {
// try {
// emailServicePort.sendEnrollmentCredentials(
// registeredUser.getEmail(),
// registeredUser.getEnrollmentId(),
// enrollmentSecret);
// registeredUser.markCredentialDispatchStatus("sent");
// return "sent";
// } catch (RuntimeException ex) {
// log.warn("Failed to dispatch enrollment credential to {}: {}",
// registeredUser.getEmail(), ex.getMessage());
// registeredUser.markCredentialDispatchStatus("pending");
// return "pending";
// }
// }
//
// private String normalizeEmail(String email) {
// if (email == null) {
// throw new BadRequestException("email is required");
// }
// String normalized = email.trim().toLowerCase(Locale.ROOT);
// if (normalized.isBlank()) {
// throw new BadRequestException("email is required");
// }
// return normalized;
// }
//
// private String normalizeRole(String role) {
// if (role == null) {
// throw new BadRequestException("role is required");
// }
// String normalized = role.trim().toLowerCase(Locale.ROOT);
// if (normalized.isBlank()) {
// throw new BadRequestException("role is required");
// }
// return normalized;
// }
//
// private void validateAllowedEmailDomain(String email) {
// int separatorIndex = email.lastIndexOf('@');
// if (separatorIndex < 0) {
// throw new BadRequestException("Only @gmail.com and @pnb.ac.id domains are
// allowed");
// }
// String domain = email.substring(separatorIndex + 1);
// if (ALLOWED_DOMAINS.contains(domain)) {
// return;
// }
// throw new BadRequestException("Only @gmail.com and @pnb.ac.id domains are
// allowed");
// }
//
// private void validateAllowedRole(String role) {
// if (ALLOWED_ROLES.contains(role)) {
// return;
// }
// throw new BadRequestException("Invalid role");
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
