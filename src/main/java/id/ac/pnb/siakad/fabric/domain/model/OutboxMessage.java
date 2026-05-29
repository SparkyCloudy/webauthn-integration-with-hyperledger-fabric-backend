package id.ac.pnb.siakad.fabric.domain.model;

import java.time.Instant;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OutboxMessage {
  private final UUID id;
  private final String aggregateType;
  private final UUID aggregateId;
  private final String eventType;
  private final String payload;
  private final Object payloadObject;
  private String status;
  private int retryCount;
  private String errorMessage;
  private Instant processedAt;

  public void markProcessed(Instant now) {
    this.status = "PROCESSED";
    this.processedAt = now;
    this.errorMessage = null;
  }

  public void incrementRetry(String errorMessage) {
    this.retryCount++;
    this.errorMessage = errorMessage;
  }

  public void markFailed(String errorMessage) {
    this.status = "FAILED";
    this.errorMessage = errorMessage;
  }

  public void resetRetry() {
    this.status = "PENDING";
    this.retryCount = 0;
    this.errorMessage = null;
  }
}
