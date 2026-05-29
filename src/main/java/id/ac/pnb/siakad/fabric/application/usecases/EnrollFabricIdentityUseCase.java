package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.UUID;

import id.ac.pnb.siakad.fabric.application.port.FabricCaClientGateway;
import id.ac.pnb.siakad.fabric.domain.FabricIdentityRepository;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricIdentity;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class EnrollFabricIdentityUseCase {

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

    // 1. Fetch current logged-in user profile
    UserProfile user = userQueryGateway.findByEmail(currentUserEmail)
        .orElseThrow(() -> new RuntimeException("Current authenticated user not found: " + currentUserEmail));

    // 2. Retrieve corresponding pre-registration state
    FabricRegistration registration = registrationRepository.findByEnrollmentId(enrollmentId)
        .orElseThrow(() -> new RuntimeException("No registration found for enrollment ID: " + enrollmentId));

    // 3. Security Check: Assert that the user trying to enroll owns the
    // registration
    if (!registration.getUserId().equals(user.id())) {
      throw new SecurityException("Unauthorized: This Fabric identity belongs to a different user account.");
    }

    // 4. Check if already enrolled
    if ("ENROLLED".equals(registration.getStatus())) {
      throw new RuntimeException("Fabric identity has already been enrolled.");
    }

    // 5. Retrieve CA Config details
    FabricCaConfig caConfig = registrationRepository.findCaConfigById(registration.getCaConfigId())
        .orElseThrow(() -> new RuntimeException("Fabric CA Configuration not found for organization."));

    // 6. Submit CSR to Fabric CA and retrieve the signed X.509 ECert PEM
    String signedCertPem = fabricCaClientGateway.enroll(caConfig, enrollmentId, enrollmentSecret,
        certificateSigningRequest);

    // 7. Persist the non-custodial wallet FabricIdentity aggregate
    FabricIdentity identity = FabricIdentity.builder()
        .id(UUID.randomUUID())
        .userId(user.id())
        .enrollmentId(enrollmentId)
        .organizationId(caConfig.getOrganizationId())
        .x509Certificate(signedCertPem)
        .encryptedPrivateKey(encryptedPrivateKeyJson)
        .encryptedDek(encryptedDekJson)
        .webauthnCredentialId(webauthnCredentialId)
        .build();

    fabricIdentityRepository.save(identity);

    // 8. Transition registration status to ENROLLED and wipe the temporary password
    registration.markEnrolled();
    registrationRepository.save(registration);

    return identity;
  }
}
