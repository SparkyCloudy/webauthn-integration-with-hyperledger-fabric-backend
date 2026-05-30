package id.ac.pnb.siakad.fabric.application.usecases;

import java.util.UUID;

import id.ac.pnb.siakad.fabric.application.dto.EnrollmentEmailPayload;
import id.ac.pnb.siakad.fabric.application.port.OutboxTriggerGateway;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.OutboxRepository;
import id.ac.pnb.siakad.fabric.domain.model.FabricRegistration;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.port.PersistenceGateway;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class ResendFabricEnrollmentEmailUseCase {

  private final FabricRegistrationRepository registrationRepository;
  private final OutboxRepository outboxRepository;
  private final UserQueryGateway userQueryGateway;
  private final OutboxTriggerGateway outboxTriggerGateway;
  private final PersistenceGateway persistenceGateway;

  public FabricRegistration execute(UUID registrationId) {
    FabricRegistration registration = registrationRepository.findById(registrationId)
        .orElseThrow(() -> new RuntimeException("Registration not found with ID: " + registrationId));

    FabricRegistration result = persistenceGateway.doInTransaction(() -> {
      registration.resetRetry();
      registrationRepository.save(registration);

      var outboxOpt = outboxRepository.findByAggregateId(registrationId);
      if (outboxOpt.isPresent()) {
        OutboxMessage outbox = outboxOpt.get();
        outbox.resetRetry();
        outboxRepository.save(outbox);
      } else {
        UserProfile user = userQueryGateway.findById(registration.getUserId());

        OutboxMessage newOutbox = OutboxMessage.builder()
            .aggregateType("FabricRegistration")
            .aggregateId(registration.getId())
            .eventType("EnrollmentCredentialsCreated")
            .payloadObject(new EnrollmentEmailPayload(
                user.email(), 
                registration.getEnrollmentId(), 
                registration.getEnrollmentSecretEncrypted()))
            .status("PENDING")
            .retryCount(0)
            .build();

        outboxRepository.save(newOutbox);
      }

      return registration;
    });

    // Awaken outbox scheduler strictly AFTER the database transaction commits successfully!
    outboxTriggerGateway.trigger();

    return result;
  }
}
