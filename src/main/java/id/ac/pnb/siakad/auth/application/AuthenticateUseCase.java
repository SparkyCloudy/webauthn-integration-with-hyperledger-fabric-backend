package id.ac.pnb.siakad.auth.application;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.auth.application.command.AuthCommand;
import id.ac.pnb.siakad.auth.application.command.WebauthnAuthCommand;
import id.ac.pnb.siakad.auth.domain.AuthenticationResult;
import id.ac.pnb.siakad.auth.domain.strategy.WebauthnStrategy;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticateUseCase {

  private final WebauthnStrategy webauthnStrategy;

  public AuthenticationResult execute(AuthCommand command) {
    return switch (command) {
      case WebauthnAuthCommand c -> webauthnStrategy.authenticate(c);
    };
  }
}
