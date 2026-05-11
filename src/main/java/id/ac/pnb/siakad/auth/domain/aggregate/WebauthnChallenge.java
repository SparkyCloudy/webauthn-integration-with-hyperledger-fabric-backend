package id.ac.pnb.siakad.auth.domain.aggregate;

import java.time.Instant;
import java.util.UUID;

import id.ac.pnb.siakad.auth.domain.ChallengePurpose;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class WebauthnChallenge {
  private UUID id;
  private byte[] challenge;
  private ChallengePurpose purpose;
  private byte[] userHandle;
  private Instant expiresAt;
  private Instant consumedAt;

  public boolean isExpired() {
    return Instant.now().isAfter(expiresAt);
  }

  public boolean isConsumed() {
    return consumedAt != null;
  }

  public boolean isValid() {
    return !isExpired() && !isConsumed();
  }

  public void consume() {
    this.consumedAt = Instant.now();
  }
}
