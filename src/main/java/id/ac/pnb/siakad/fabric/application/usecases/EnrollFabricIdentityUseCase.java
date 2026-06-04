package id.ac.pnb.siakad.fabric.application.usecases;

import id.ac.pnb.siakad.fabric.application.port.FabricCaClientGateway;
import id.ac.pnb.siakad.fabric.domain.FabricIdentityRepository;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricIdentity;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.shared.application.port.PersistenceGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class EnrollFabricIdentityUseCase {

  private final LoggerGateway loggerGateway;
  private final PersistenceGateway persistenceGateway;

  private final FabricRegistrationRepository registrationRepository;
  private final FabricIdentityRepository fabricIdentityRepository;
  private final FabricCaClientGateway fabricCaClientGateway;
  private final UserQueryGateway userQueryGateway;

  public FabricIdentity execute(
      String currentUserEmail,
      String enrollmentId,
      String enrollmentSecret,
      String publicKeyPem,
      String certificateSigningRequest,
      String encryptedPrivateKeyJson,
      String encryptedDekJson,
      String webauthnCredentialId) {

    loggerGateway.info("Starting Fabric identity enrollment for email: {}, enrollmentId: {}", currentUserEmail,
        enrollmentId);

    UserProfile user = userQueryGateway.findByEmail(currentUserEmail)
        .orElseThrow(() -> new RuntimeException("Current authenticated user not found: " + currentUserEmail));

    FabricRegistration registration = registrationRepository.findByEnrollmentId(enrollmentId)
        .orElseThrow(() -> new RuntimeException("No registration found for enrollment ID: " + enrollmentId));

    // Security Check: Assert that the user trying to enroll owns the registration
    if (!registration.getUserId().equals(user.id())) {
      loggerGateway.error("Enrollment owner mismatch. Expected user ID: {}, found: {}", registration.getUserId(),
          user.id());
      throw new SecurityException("Unauthorized: This Fabric identity belongs to a different user account.");
    }

    if ("ENROLLED".equals(registration.getStatus())) {
      throw new RuntimeException("Fabric identity has already been enrolled.");
    }

    FabricCaConfig caConfig = registrationRepository.findCaConfigById(registration.getCaConfigId())
        .orElseThrow(() -> new RuntimeException("Fabric CA Configuration not found for organization."));

    loggerGateway.info("Submitting CSR to Fabric CA for enrollment ID: {}", enrollmentId);
    String signedCertPem = fabricCaClientGateway.enroll(caConfig, enrollmentId, enrollmentSecret,
        certificateSigningRequest);

    FabricIdentity identity = FabricIdentity.builder()
        .userId(user.id())
        .enrollmentId(enrollmentId)
        .organizationId(caConfig.getOrganizationId())
        .x509Certificate(signedCertPem)
        .encryptedPrivateKey(encryptedPrivateKeyJson)
        .encryptedDek(encryptedDekJson)
        .webauthnCredentialId(webauthnCredentialId)
        .build();

    loggerGateway.info("Persisting Fabric identity and marking registration as ENROLLED for ID: {}", enrollmentId);
    persistenceGateway.doInTransaction(() -> {
      fabricIdentityRepository.save(identity);
      registration.markEnrolled();
      registrationRepository.save(registration);
    });

    loggerGateway.info("Fabric identity enrollment completed successfully for enrollmentId: {}", enrollmentId);
    return identity;
  }
}
