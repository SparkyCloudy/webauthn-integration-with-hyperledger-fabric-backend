package id.ac.pnb.siakad.auth.domain.aggregate;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class WebauthnCredential {
  private UUID id;
  private byte[] credentialId;
  private byte[] publicKeyCose;
  private long signCount;
  private byte[] aaguid;
  private String transports;
  private boolean uvInitialized;
  private boolean backedUp;
  private String label;
  private Instant lastUsedAt;

  public void updateSignCount(long newSignCount) {
    if (newSignCount > this.signCount) {
      this.signCount = newSignCount;
      this.lastUsedAt = Instant.now();
    }
  }
}
