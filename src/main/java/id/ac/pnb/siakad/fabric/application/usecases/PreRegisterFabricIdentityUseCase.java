package id.ac.pnb.siakad.fabric.application.usecases;

import id.ac.pnb.siakad.fabric.application.dto.EnrollmentEmailPayload;
import id.ac.pnb.siakad.fabric.application.port.FabricCaClientGateway;
import id.ac.pnb.siakad.fabric.application.port.OutboxTriggerGateway;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.OutboxRepository;
import id.ac.pnb.siakad.fabric.domain.model.EnrollmentId;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaRoute;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.fabric.domain.service.FabricCaRouter;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.port.PersistenceGateway;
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
  private final FabricCaRouter fabricCaRouter;
  private final PersistenceGateway persistenceGateway;

  public FabricRegistration execute(String email, String role) {
    UserProfile user = userQueryGateway.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User with email " + email + " is not pre-registered in the system."));

    if (registrationRepository.findByUserId(user.id()).isPresent()) {
      throw new RuntimeException("Fabric registration already exists for user: " + email);
    }

    // Resolve the appropriate Fabric CA Route based on the user's role
    FabricCaRoute route = fabricCaRouter.route(role);
    FabricCaConfig caConfig = registrationRepository.findCaConfigByOrganizationId(route.targetOrg())
        .orElseThrow(
            () -> new RuntimeException("Fabric CA Configuration not found for Organization: " + route.targetOrg()));

    // Generate enrollment id and secret
    EnrollmentId enrollmentId = EnrollmentId.generate(email, role);
    String enrollmentSecret = fabricCaClientGateway.register(caConfig, enrollmentId.value(), role, route.affiliation());

    // Persist the registration and outbox message atomically. REQUIRES_NEW
    // because this use case runs inside an AFTER_COMMIT event callback, where a
    // plain (REQUIRED) transaction would join the already-committed originating
    // transaction and silently fail to persist.
    FabricRegistration registration = persistenceGateway.doInNewTransaction(() -> {
      FabricRegistration reg = FabricRegistration.builder()
          .userId(user.id())
          .enrollmentId(enrollmentId.value())
          .enrollmentSecretEncrypted(enrollmentSecret) // Encrypted temporarily
          .caConfigId(caConfig.getId())
          .role(role)
          .status("PENDING_EMAIL")
          .emailRetryCount(0)
          .build();

      registrationRepository.save(reg);

      OutboxMessage outbox = OutboxMessage.builder()
          .aggregateType("FabricRegistration")
          .aggregateId(reg.getUserId())
          .eventType("EnrollmentCredentialsCreated")
          .payloadObject(new EnrollmentEmailPayload(email, enrollmentId.value(), enrollmentSecret))
          .status("PENDING")
          .retryCount(0)
          .build();

      outboxRepository.save(outbox);

      return reg;
    });

    // Awaken outbox scheduler strictly AFTER the database transaction commits
    // successfully!
    outboxTriggerGateway.trigger();

    return registration;
  }
}
