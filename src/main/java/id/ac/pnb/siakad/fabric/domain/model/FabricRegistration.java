package id.ac.pnb.siakad.fabric.domain.model;

import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FabricRegistration {

  private final UUID id;
  private final UUID userId;
  private final String enrollmentId;
  private String enrollmentSecretEncrypted;
  private final UUID caConfigId;
  private final String role;
  private String status;
  private int emailRetryCount;

  public void markEmailSent() {
    this.status = "EMAIL_SENT";
  }

  public void markEnrolled() {
    this.status = "ENROLLED";
    this.enrollmentSecretEncrypted = null; // Security hygiene: clear secret
  }

  public void incrementRetry() {
    this.emailRetryCount++;
  }

  public void markFailed() {
    this.status = "FAILED";
  }

  public void resetRetry() {
    this.status = "PENDING_EMAIL";
    this.emailRetryCount = 0;
  }
}
