package id.ac.pnb.siakad.auth.domain;

public sealed interface AuthenticationResult permits AuthenticationResult.Success, AuthenticationResult.Failure {
  record Success(AuthTokens tokens) implements AuthenticationResult {
  }

  record Failure(String reason) implements AuthenticationResult {
  }

  static AuthenticationResult success(AuthTokens tokens) {
    return new Success(tokens);
  }

  static AuthenticationResult failure(String reason) {
    return new Failure(reason);
  }
}
