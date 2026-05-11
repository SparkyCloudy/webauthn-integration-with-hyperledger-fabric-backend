package id.ac.pnb.siakad.auth.application.command;

public record GoogleOAuth2Command(String idToken) implements AuthCommand {

}
