package id.ac.pnb.siakad.fabric.api;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import id.ac.pnb.siakad.shared.api.dto.ApiResponse;

/*
@RestController
@RequestMapping("/api/fabric/debug")
*/
public class FabricDebugController {

  private static final Path DEBUG_DIR = Path.of("debug_keys");

  @PostMapping("/save-keys")
  public ResponseEntity<ApiResponse<Map<String, Object>>> saveKeys(@RequestBody Map<String, String> request) {
    String enrollmentId = request.get("enrollmentId");
    String privateKeyPem = request.get("privateKeyPem");
    String publicKeyPem = request.get("publicKeyPem");
    String csrPem = request.get("csrPem");

    if (enrollmentId == null || enrollmentId.isBlank()) {
      return ResponseEntity.badRequest().body(new ApiResponse<>("enrollmentId is required", null));
    }

    try {
      Files.createDirectories(DEBUG_DIR);
      if (privateKeyPem != null) {
        Files.writeString(DEBUG_DIR.resolve(enrollmentId + "_private.pem"), privateKeyPem);
      }
      if (publicKeyPem != null) {
        Files.writeString(DEBUG_DIR.resolve(enrollmentId + "_public.pem"), publicKeyPem);
      }
      if (csrPem != null) {
        Files.writeString(DEBUG_DIR.resolve(enrollmentId + "_csr.pem"), csrPem);
      }

      System.out.println("[DEBUG] Successfully saved enrollment keys for: " + enrollmentId);
      return ResponseEntity.ok(new ApiResponse<>("Keys saved successfully", Map.of("saved", true)));
    } catch (IOException e) {
      System.err.println("[DEBUG] Failed to save keys: " + e.getMessage());
      return ResponseEntity.internalServerError().body(new ApiResponse<>("Failed to save keys: " + e.getMessage(), null));
    }
  }

  @PostMapping("/compare-key")
  public ResponseEntity<ApiResponse<Map<String, Object>>> compareKey(@RequestBody Map<String, String> request) {
    String enrollmentId = request.get("enrollmentId");
    String decryptedPrivateKeyPem = request.get("decryptedPrivateKeyPem");

    if (enrollmentId == null || enrollmentId.isBlank() || decryptedPrivateKeyPem == null) {
      return ResponseEntity.badRequest().body(new ApiResponse<>("enrollmentId and decryptedPrivateKeyPem are required", null));
    }

    try {
      Files.createDirectories(DEBUG_DIR);
      // Save decrypted key for debug verification
      Files.writeString(DEBUG_DIR.resolve(enrollmentId + "_decrypted_private.pem"), decryptedPrivateKeyPem);

      Path originalKeyPath = DEBUG_DIR.resolve(enrollmentId + "_private.pem");
      boolean match = false;
      String message = "Original private key file not found";

      if (Files.exists(originalKeyPath)) {
        String originalKeyPem = Files.readString(originalKeyPath);
        String normalizedOriginal = normalizePem(originalKeyPem);
        String normalizedDecrypted = normalizePem(decryptedPrivateKeyPem);
        match = normalizedOriginal.equals(normalizedDecrypted);
        message = match ? "MATCH: Decrypted key matches original enrollment key!" 
                        : "MISMATCH: Decrypted key does NOT match original enrollment key!";
      }

      if (match) {
        System.out.println("\u001B[32m[DEBUG] SUCCESS: Decrypted private key matches original enrollment key for user: " + enrollmentId + "\u001B[0m");
      } else {
        System.err.println("\u001B[31m[DEBUG] WARNING: Decrypted private key does NOT match original enrollment key for user: " + enrollmentId + "\u001B[0m");
      }

      return ResponseEntity.ok(new ApiResponse<>(message, Map.of(
          "match", match,
          "enrollmentId", enrollmentId
      )));
    } catch (IOException e) {
      System.err.println("[DEBUG] Failed to compare keys: " + e.getMessage());
      return ResponseEntity.internalServerError().body(new ApiResponse<>("Failed to compare keys: " + e.getMessage(), null));
    }
  }

  private String normalizePem(String pem) {
    if (pem == null) return "";
    return pem.replace("\r\n", "\n")
              .replace("\r", "\n")
              .replace("-----BEGIN PRIVATE KEY-----", "")
              .replace("-----END PRIVATE KEY-----", "")
              .replaceAll("\\s+", "")
              .trim();
  }
}
