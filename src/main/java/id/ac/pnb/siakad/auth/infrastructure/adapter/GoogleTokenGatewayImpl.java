package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.Collections;

import org.springframework.stereotype.Component;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import id.ac.pnb.siakad.auth.application.dto.GoogleProfile;
import id.ac.pnb.siakad.auth.application.port.GoogleTokenGateway;
import id.ac.pnb.siakad.shared.application.exception.UnauthorizedException;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.shared.infrastructure.properties.OAuth2Properties;

@Component
public class GoogleTokenGatewayImpl implements GoogleTokenGateway {

  private final LoggerGateway log;
  private final GoogleIdTokenVerifier verifier;

  public GoogleTokenGatewayImpl(OAuth2Properties oAuth2Properties, LoggerGateway log) {
    this.log = log;
    this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
        .setAudience(Collections.singletonList(oAuth2Properties.getGoogleClientId()))
        .build();
  }

  @Override
  public GoogleProfile verifyToken(String idTokenString) {
    try {
      log.info("Verifying Google ID token");
      GoogleIdToken idToken = verifier.verify(idTokenString);

      if (idToken == null) {
        throw new UnauthorizedException("Invalid or expired Google token");
      }

      var payload = idToken.getPayload();
      return new GoogleProfile(
          payload.getSubject(),
          payload.getEmail(),
          payload.getEmailVerified(),
          (String) payload.get("name"),
          (String) payload.get("given_name"),
          (String) payload.get("family_name"),
          (String) payload.get("picture"));
    } catch (Exception e) {
      log.error("Token verification failed", e);
      throw new UnauthorizedException("Invalid or expired Google token");
    }
  }
}
