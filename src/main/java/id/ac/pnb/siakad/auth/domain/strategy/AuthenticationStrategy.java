package id.ac.pnb.siakad.auth.domain.strategy;

import id.ac.pnb.siakad.auth.application.command.AuthCommand;
import id.ac.pnb.siakad.auth.domain.AuthenticationResult;

public interface AuthenticationStrategy<T extends AuthCommand> {
  AuthenticationResult authenticate(T command);
}
