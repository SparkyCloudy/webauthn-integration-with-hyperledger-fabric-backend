package id.ac.pnb.siakad.auth.application;

import org.springframework.stereotype.Service;

import id.ac.pnb.siakad.auth.application.command.AuthCommand;
import id.ac.pnb.siakad.auth.application.command.GoogleOAuth2Command;
import id.ac.pnb.siakad.auth.application.command.WebauthnAuthCommand;
import id.ac.pnb.siakad.auth.domain.AuthenticationResult;
import id.ac.pnb.siakad.auth.infrastructure.adapter.GoogleOAuth2Strategy;
import id.ac.pnb.siakad.auth.infrastructure.adapter.WebauthnStrategy;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticateUseCase {

  // TODO: refactor and separate it from authentication, its for transaction
  // signing to blockchain
  private final WebauthnStrategy webauthnStrategy;

  private final GoogleOAuth2Strategy googleOAuth2Strategy;

  public AuthenticationResult execute(AuthCommand command) {
    return switch (command) {
      case WebauthnAuthCommand c -> webauthnStrategy.authenticate(c);
      case GoogleOAuth2Command c -> googleOAuth2Strategy.authenticate(c);
    };
  }
}
