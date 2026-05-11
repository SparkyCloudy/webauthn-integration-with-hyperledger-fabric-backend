package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import id.ac.pnb.siakad.auth.application.port.GoogleTokenGateway;
import id.ac.pnb.siakad.auth.domain.GoogleProfile;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class GoogleTokenAdapter implements GoogleTokenGateway {

  private final GoogleIdTokenVerifier verifier;

  public GoogleTokenAdapter(@Value("${oauth2.google.client-id}") String clientId) {
    this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
        .setAudience(Collections.singletonList(clientId))
        .build();
  }

  @Override
  public GoogleProfile verifyToken(String idTokenString) {
    try {
      log.trace("Verifying Google ID token: {}", idTokenString);
      GoogleIdToken idToken = verifier.verify(idTokenString);

      if (idToken == null) {
        log.error("Invalid Google ID token.");
        throw new IllegalArgumentException("Invalid ID token.");
      }

      GoogleIdToken.Payload payload = idToken.getPayload();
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
      throw new IllegalArgumentException("Token verification failed: " + e.getMessage());
    }
  }
}
