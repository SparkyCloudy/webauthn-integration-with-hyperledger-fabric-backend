package id.ac.pnb.siakad.auth.application.command;

public sealed interface AuthCommand permits WebauthnAuthCommand, GoogleOAuth2Command {
}
