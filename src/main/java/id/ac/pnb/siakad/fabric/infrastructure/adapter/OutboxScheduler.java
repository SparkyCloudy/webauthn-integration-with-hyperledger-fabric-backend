package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.fabric.application.port.EmailSenderGateway;
import id.ac.pnb.siakad.fabric.application.port.OutboxTriggerGateway;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.domain.OutboxRepository;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.shared.application.port.PersistenceGateway;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class OutboxScheduler implements OutboxTriggerGateway {

  private final OutboxRepository outboxRepository;
  private final FabricRegistrationRepository registrationRepository;
  private final EmailSenderGateway emailSenderGateway;
  private final LoggerGateway log;
  private final ObjectMapper objectMapper;
  private final PersistenceGateway persistenceGateway;

  private final AtomicBoolean active = new AtomicBoolean(false);
  private final AtomicBoolean processing = new AtomicBoolean(false);

  @Override
  public void trigger() {
    log.info("Outbox awakened dynamically by a new registration event! Triggering immediate processing.");
    active.set(true);
    CompletableFuture.runAsync(this::pollAndProcessOutbox);
  }

  @Scheduled(fixedDelay = 10000)
  public void scheduledTick() {
    pollAndProcessOutbox();
  }

  public void pollAndProcessOutbox() {
    if (!active.get() || !processing.compareAndSet(false, true)) {
      return;
    }

    try {
      List<OutboxMessage> pendingMessages = outboxRepository.findPendingMessages(10);
      if (pendingMessages.isEmpty()) {
        log.info("Outbox queue is empty. Transitioning outbox scheduler to SLEEP state.");
        active.set(false);
        return;
      }

      log.info("Processing {} active outbox messages...", pendingMessages.size());

      persistenceGateway.doInTransaction(() -> {
        List<UUID> ids = pendingMessages.stream().map(OutboxMessage::getId).toList();
        List<OutboxMessage> lockedMessages = outboxRepository.findAllByIdForUpdate(ids);
        processMessages(lockedMessages);
      });

    } finally {
      processing.set(false);
    }
  }

  private void processMessages(List<OutboxMessage> messages) {
    for (OutboxMessage message : messages) {
      if (!"PENDING".equals(message.getStatus())) {
        continue;
      }
      try {
        processSingleMessage(message);
      } catch (Exception e) {
        handleMessageFailure(message, e);
      }
    }
  }

  private void processSingleMessage(OutboxMessage message) throws Exception {
    EmailPayload payload = objectMapper.readValue(message.getPayload(), EmailPayload.class);

    emailSenderGateway.sendEnrollmentCredentials(
        payload.getEmail(), payload.getEnrollmentId(), payload.getEnrollmentSecret());

    message.markProcessed(Instant.now());
    outboxRepository.save(message);

    registrationRepository.findByEnrollmentId(payload.getEnrollmentId())
        .ifPresent(registration -> {
          registration.markEmailSent();
          registrationRepository.save(registration);
        });

    log.info("Successfully dispatched enrollment email outbox item for: {}", payload.getEnrollmentId());
  }

  private void handleMessageFailure(OutboxMessage message, Exception e) {
    log.error("Failed to process outbox message: {}. Reason: {}", message.getId(), e.getMessage());

    message.incrementRetry(e.getMessage());
    if (message.getRetryCount() >= 5) {
      message.markFailed(e.getMessage());
      markRegistrationAsFailed(message);
    }

    outboxRepository.save(message);
  }

  private void markRegistrationAsFailed(OutboxMessage message) {
    try {
      EmailPayload payload = objectMapper.readValue(message.getPayload(), EmailPayload.class);
      registrationRepository.findByEnrollmentId(payload.getEnrollmentId())
          .ifPresent(registration -> {
            registration.markFailed();
            registrationRepository.save(registration);
          });
    } catch (Exception ex) {
      log.error("Failed to update registration status to FAILED: {}", ex.getMessage());
    }
  }

  @lombok.Getter
  @lombok.Setter
  @lombok.NoArgsConstructor
  @lombok.AllArgsConstructor
  public static class EmailPayload {
    private String email;
    private String enrollmentId;
    private String enrollmentSecret;
  }
}
