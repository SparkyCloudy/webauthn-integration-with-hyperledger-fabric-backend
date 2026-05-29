package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import id.ac.pnb.siakad.fabric.application.port.EmailSenderGateway;
import id.ac.pnb.siakad.fabric.domain.FabricRegistrationRepository;
import id.ac.pnb.siakad.fabric.application.port.OutboxTriggerGateway;
import id.ac.pnb.siakad.fabric.domain.OutboxRepository;
import id.ac.pnb.siakad.fabric.domain.model.OutboxMessage;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import tools.jackson.databind.ObjectMapper;

@Component
public class OutboxScheduler implements OutboxTriggerGateway {

  private final OutboxRepository outboxRepository;
  private final FabricRegistrationRepository registrationRepository;
  private final EmailSenderGateway emailSenderGateway;
  private final LoggerGateway log;
  private final ObjectMapper objectMapper;
  private final TransactionTemplate transactionTemplate;

  // The Sleep/Wakeup State: false = sleeping (zero database queries)
  private final AtomicBoolean active = new AtomicBoolean(false);

  // Concurrency Guard: ensures only one worker thread runs the outbox processing
  // loop at a time
  private final AtomicBoolean processing = new AtomicBoolean(false);

  public OutboxScheduler(
      OutboxRepository outboxRepository,
      FabricRegistrationRepository registrationRepository,
      EmailSenderGateway emailSenderGateway,
      LoggerGateway log,
      ObjectMapper objectMapper,
      PlatformTransactionManager transactionManager) {
    this.outboxRepository = outboxRepository;
    this.registrationRepository = registrationRepository;
    this.emailSenderGateway = emailSenderGateway;
    this.log = log;
    this.objectMapper = objectMapper;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
  }

  @Override
  public void trigger() {
    log.info("Outbox awakened dynamically by a new registration event! Triggering immediate processing.");
    active.set(true);
    // Asynchronously wake up and run the dispatch loop immediately (no delay for
    // the user!)
    CompletableFuture.runAsync(this::pollAndProcessOutbox);
  }

  @Scheduled(fixedDelay = 10000) // Scheduler tick every 10 seconds (mainly for retries during active state)
  public void scheduledTick() {
    pollAndProcessOutbox();
  }

  public void pollAndProcessOutbox() {
    // 1. If sleeping, return immediately. ZERO database queries are executed!
    if (!active.get()) {
      return;
    }

    // 2. Concurrency check: skip execution if another thread is currently
    // processing
    if (!processing.compareAndSet(false, true)) {
      return;
    }

    try {
      // 3. Query pending messages outside database transactions
      List<OutboxMessage> pendingMessages = outboxRepository.findPendingMessages(10);

      if (pendingMessages.isEmpty()) {
        log.info("Outbox queue is empty. Transitioning outbox scheduler to SLEEP state (No database polling).");
        active.set(false); // Go back to sleep
        return;
      }

      log.info("Processing {} active outbox messages...", pendingMessages.size());

      // 4. Open transaction context to commit the processing updates
      transactionTemplate.execute(status -> {
        // Collect IDs to lock
        List<UUID> ids = pendingMessages.stream()
            .map(OutboxMessage::getId)
            .collect(java.util.stream.Collectors.toList());

        // Perform DB-level lock (SELECT ... FOR UPDATE)
        List<OutboxMessage> lockedMessages = outboxRepository.findAllByIdForUpdate(ids);

        for (OutboxMessage message : lockedMessages) {
          // Double-check status inside transaction to handle concurrent race conditions
          // safely
          if (!"PENDING".equals(message.getStatus())) {
            continue;
          }

          try {
            EmailPayload payload = objectMapper.readValue(message.getPayload(), EmailPayload.class);

            emailSenderGateway.sendEnrollmentCredentials(
                payload.getEmail(), payload.getEnrollmentId(), payload.getEnrollmentSecret());

            message.markProcessed(Instant.now());
            outboxRepository.save(message);

            var registrationOpt = registrationRepository.findByEnrollmentId(payload.getEnrollmentId());
            if (registrationOpt.isPresent()) {
              var registration = registrationOpt.get();
              registration.markEmailSent();
              registrationRepository.save(registration);
            }

            log.info("Successfully dispatched enrollment email outbox item for: {}", payload.getEnrollmentId());

          } catch (Exception e) {
            log.error("Failed to process outbox message: {}. Reason: {}", message.getId(), e.getMessage());

            message.incrementRetry(e.getMessage());
            if (message.getRetryCount() >= 5) {
              message.markFailed(e.getMessage());

              try {
                EmailPayload payload = objectMapper.readValue(message.getPayload(), EmailPayload.class);
                var registrationOpt = registrationRepository.findByEnrollmentId(payload.getEnrollmentId());
                if (registrationOpt.isPresent()) {
                  var registration = registrationOpt.get();
                  registration.markFailed();
                  registrationRepository.save(registration);
                }
              } catch (Exception ex) {
                log.error("Failed to update registration status to FAILED: {}", ex.getMessage());
              }
            }

            outboxRepository.save(message);
          }
        }
        return null;
      });

    } finally {
      processing.set(false); // Always unlock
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
