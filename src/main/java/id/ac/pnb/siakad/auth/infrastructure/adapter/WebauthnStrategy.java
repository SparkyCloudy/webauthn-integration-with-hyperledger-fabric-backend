package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.auth.application.command.WebauthnAuthCommand;
import id.ac.pnb.siakad.auth.application.port.AuthenticationStrategy;
import id.ac.pnb.siakad.auth.domain.AuthenticationResult;
import lombok.RequiredArgsConstructor;

// TODO: refactor and separate it from authentication, its for transaction signing to blockchain
@Service
@RequiredArgsConstructor
public class WebauthnStrategy implements AuthenticationStrategy<WebauthnAuthCommand> {

  @Override
  public AuthenticationResult authenticate(WebauthnAuthCommand command) {
    // TODO: Implementasi verifikasi WebAuthn4j sebenarnya

    boolean success = command.getUserHandle() != null;

    // return new AuthenticationResult(
    // success,
    // command.getUserHandle(),
    // Optional.empty());
    throw new UnsupportedOperationException("WebAuthn authentication not implemented yet");
  }
}
