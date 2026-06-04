package id.ac.pnb.siakad.auth.api;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import id.ac.pnb.siakad.auth.api.dto.PasskeySummary;
import id.ac.pnb.siakad.auth.api.dto.RenamePasskeyRequest;
import id.ac.pnb.siakad.auth.application.port.JwtGateway;
import id.ac.pnb.siakad.auth.infrastructure.database.UserCredentialJpaEntity;
import id.ac.pnb.siakad.auth.infrastructure.database.UserCredentialJpaRepository;
import id.ac.pnb.siakad.shared.application.exception.ForbiddenException;
import id.ac.pnb.siakad.shared.application.exception.BadRequestException;
import id.ac.pnb.siakad.shared.application.port.AaguidProvider;
import id.ac.pnb.siakad.user.application.dto.UserProfile;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/me/passkeys")
@RequiredArgsConstructor
@Validated
public class PasskeyController {

  private final UserCredentialJpaRepository credentialRepository;
  private final UserQueryGateway userQueryGateway;
  private final JwtGateway jwtGateway;
  private final AaguidProvider aaguidProvider;

  @GetMapping
  public ResponseEntity<List<PasskeySummary>> getPasskeys(Principal principal, HttpServletRequest request) {
    UserProfile user = getAuthenticatedUser(principal);
    String currentCredentialId = getAuthCredentialIdFromRequest(request);

    List<PasskeySummary> summaries = credentialRepository.findByUserId(user.id()).stream()
        .map(entity -> {
          String aaguid = aaguidProvider.extractAaguid(entity.getAttestationObject());
          String label = entity.getLabel();
          if (label == null || label.isBlank() || "Unnamed Authenticator".equalsIgnoreCase(label)) {
            label = aaguid != null ? aaguidProvider.getDeviceName(aaguid) : "Unnamed Authenticator";
          }
          return new PasskeySummary(
              entity.getCredentialId(),
              label,
              entity.getCreatedAt(),
              entity.getLastUsed(),
              entity.getCredentialId().equals(currentCredentialId),
              aaguid);
        })
        .collect(Collectors.toList());

    return ResponseEntity.ok(summaries);
  }

  @PutMapping("/{credentialId}")
  public ResponseEntity<?> renamePasskey(
      Principal principal,
      @PathVariable String credentialId,
      @Valid @RequestBody RenamePasskeyRequest request) {

    UserProfile user = getAuthenticatedUser(principal);
    UserCredentialJpaEntity entity = credentialRepository.findById(credentialId)
        .orElseThrow(() -> new BadRequestException("Credential not found"));

    if (!entity.getUserId().equals(user.id())) {
      throw new ForbiddenException("Unauthorized: Cannot manage another user's credential");
    }

    entity.setLabel(request.device_label());
    credentialRepository.save(entity);

    return ResponseEntity.ok(Map.of(
        "credential_id", credentialId,
        "device_label", request.device_label(),
        "status", "updated"));
  }

  @DeleteMapping("/{credentialId}")
  public ResponseEntity<?> revokePasskey(Principal principal, @PathVariable String credentialId) {
    UserProfile user = getAuthenticatedUser(principal);

    List<UserCredentialJpaEntity> userCredentials = credentialRepository.findByUserId(user.id());

    UserCredentialJpaEntity target = userCredentials.stream()
        .filter(c -> c.getCredentialId().equals(credentialId))
        .findFirst()
        .orElseThrow(() -> new BadRequestException("Credential not found"));

    if (userCredentials.size() <= 1) {
      throw new BadRequestException("Cannot revoke the last remaining security key. Register a backup key first.");
    }

    credentialRepository.delete(target);

    return ResponseEntity.ok(Map.of(
        "credential_id", credentialId,
        "status", "revoked"));
  }

  private UserProfile getAuthenticatedUser(Principal principal) {
    return userQueryGateway.findByEmail(principal.getName())
        .orElseThrow(() -> new ForbiddenException("User profile not found."));
  }

  private String getAuthCredentialIdFromRequest(HttpServletRequest request) {
    String authHeader = request.getHeader("Authorization");
    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      String jwt = authHeader.substring(7);
      try {
        Map<String, Object> claims = jwtGateway.extractClaims(jwt);
        return (String) claims.get("auth_credential_id");
      } catch (Exception e) {
        // Ignore parsing errors
      }
    }
    return null;
  }
}
