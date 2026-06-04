package id.ac.pnb.siakad.auth.api;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.shared.infrastructure.properties.WebauthnProperties;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class WebAuthnWellKnownController {

  private final WebauthnProperties webauthnProperties;

  @GetMapping(value = "/.well-known/webauthn", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Map<String, Object>> getWebauthnWellKnown() {
    return ResponseEntity.ok(Map.of("origins", webauthnProperties.getOrigins()));
  }
}
