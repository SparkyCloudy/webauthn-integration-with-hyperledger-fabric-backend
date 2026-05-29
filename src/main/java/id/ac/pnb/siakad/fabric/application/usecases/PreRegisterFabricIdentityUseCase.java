package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.UUID;

import id.ac.pnb.siakad.fabric.application.port.FabricCaClientGateway;
import id.ac.pnb.siakad.fabric.application.port.OutboxTriggerGateway;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.OutboxRepository;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class PreRegisterFabricIdentityUseCase {

  private final UserQueryGateway userQueryGateway;
  private final FabricRegistrationRepository registrationRepository;
  private final FabricCaClientGateway fabricCaClientGateway;
  private final OutboxRepository outboxRepository;
  private final OutboxTriggerGateway outboxTriggerGateway;

  public FabricRegistration execute(String email, String role) {
    // 1. Resolve the User from the User module
    UserProfile user = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User with email " + email + " is not pre-registered in the system."));

    // 2. Prevent duplicate Fabric registrations
    if (registrationRepository.findByUserId(user.id()).isPresent()) {
      throw new RuntimeException("Fabric registration already exists for user: " + email);
    }

    // 3. Resolve or bootstrap the Fabric CA configuration for the Org/Role
    String targetOrg = "Org1MSP"; // Standard org
    FabricCaConfig caConfig = registrationRepository.findCaConfigByOrganizationId(targetOrg)
        .orElseGet(() -> {
          // Auto-bootstrap standard configuration if not present
          FabricCaConfig newConfig = FabricCaConfig.builder()
              .id(UUID.randomUUID())
              .organizationId(targetOrg)
              .caUrl("http://localhost:7054")
              .caName("ca-org1")
              .registrarId("admin")
              .registrarSecretEncrypted("adminpw") // Raw or encrypted bootstrap secret
              .tlsCaChainPem("")
              .build();
          registrationRepository.saveCaConfig(newConfig);
          return newConfig;
        });

    // 4. Generate unique Fabric CA Enrollment ID
    String emailPrefix = email.split("@")[0].replaceAll("[^a-zA-Z0-9]", "");
    String enrollmentId = role.toLowerCase() + "_" + emailPrefix;

    // 5. Call Fabric CA REST Endpoint to register
    String enrollmentSecret = fabricCaClientGateway.register(caConfig, enrollmentId, role, "org1.department1");

    // 6. Write FabricRegistration JpaEntity
    FabricRegistration registration = FabricRegistration.builder()
        .id(UUID.randomUUID())
        .userId(user.id())
        .enrollmentId(enrollmentId)
        .enrollmentSecretEncrypted(enrollmentSecret) // Encrypted temporarily
        .caConfigId(caConfig.getId())
        .role(role)
        .status("PENDING_EMAIL")
        .emailRetryCount(0)
        .build();

    registrationRepository.save(registration);

    // 7. Write transactional Outbox Message for email delivery
    String payload = String.format(
        "{\"email\":\"%s\",\"enrollmentId\":\"%s\",\"enrollmentSecret\":\"%s\"}",
        email, enrollmentId, enrollmentSecret);

    OutboxMessage outbox = OutboxMessage.builder()
        .id(UUID.randomUUID())
        .aggregateType("FabricRegistration")
        .aggregateId(registration.getId())
        .eventType("EnrollmentCredentialsCreated")
        .payload(payload)
        .status("PENDING")
        .retryCount(0)
        .build();

    outboxRepository.save(outbox);

    // Awaken outbox scheduler to process the message immediately
    outboxTriggerGateway.trigger();

    return registration;
  }
}
