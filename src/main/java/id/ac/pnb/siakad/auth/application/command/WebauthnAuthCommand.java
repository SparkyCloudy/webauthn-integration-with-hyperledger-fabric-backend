package id.ac.pnb.siakad.auth.application.command;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
// TODO: refactor and separate it from authentication, its for transaction
// signing to blockchain
public final class WebauthnAuthCommand implements AuthCommand {
  private final String userHandle;
  private final Object assertionResponse;
}
