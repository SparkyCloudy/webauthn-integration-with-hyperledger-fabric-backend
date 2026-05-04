package id.ac.pnb.siakad.auth.application.command;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public final class WebauthnAuthCommand implements AuthCommand {
  private final String userHandle;
  private final Object assertionResponse;
}
