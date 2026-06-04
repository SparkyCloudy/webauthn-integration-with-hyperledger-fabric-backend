package id.ac.pnb.siakad.shared.infrastructure.adapter;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.webauthn4j.converter.util.ObjectConverter;
import com.webauthn4j.data.attestation.AttestationObject;
import com.webauthn4j.util.Base64UrlUtil;

import id.ac.pnb.siakad.shared.application.port.AaguidProvider;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class FidoAaguidProvider implements AaguidProvider {

  private final LoggerGateway log;

  // TODO: The community-maintained passkeydeveloper repository may eventually be/
  // deprecated or archived if/when the official FIDO Alliance Metadata Service
  // (MDS) comprehensively providers. If that occurs, this source URL should be
  // migrated to the official MDS3 JWT endpoint.
  private static final String AAGUID_JSON_URL = "https://raw.githubusercontent.com/passkeydeveloper/passkey-authenticator-aaguids/main/aaguid.json";

  private final ObjectConverter objectConverter = new ObjectConverter();
  private final Map<String, String> mdsCache = new ConcurrentHashMap<>();

  private static final Map<String, String> STATIC_FALLBACKS = Map.of(
      "50726f746f6e5061737350726f746f6e", "Proton Pass",
      "6028b01ab09a4c24af84f7b6b0a61ec2", "Windows Hello",
      "adce000235bcc60a2b7b40b2fed21711", "Windows Hello",
      "dd3997c3cc82411a8e2cde2e49666b03", "Apple iCloud Keychain",
      "ea9b8b66ff0147b59f1c60d1b329f6d7", "Google Password Manager",
      "ea9b8d664d011d213ce4b6b48cb575d4", "Google Password Manager",
      "2d201c10e2b24d2baa3bce2d547f8b90", "1Password");

  @PostConstruct
  public void init() {
    loadLocalAaguidCache();
    ForkJoinPool.commonPool().execute(this::checkAndDownloadAaguidBlob);
  }

  @Scheduled(cron = "0 0 0 1 * *")
  public void scheduledMonthlyUpdate() {
    log.info("Triggering scheduled monthly FIDO AAGUID cache update check.");
    checkAndDownloadAaguidBlob();
  }

  private File getTargetFile() {
    File devResourcesDir = new File("src/main/resources");
    if (devResourcesDir.exists() && devResourcesDir.isDirectory()) {
      return new File(devResourcesDir, "aaguid.json");
    }
    return new File("aaguid.json");
  }

  private void loadLocalAaguidCache() {
    try {
      File file = getTargetFile();
      if (file.exists()) {
        log.info("Loading AAGUID cache from filesystem path: {}", file.getAbsolutePath());
        JsonNode root = objectConverter.getJsonMapper().readTree(file);
        populateCacheFromJson(root);
        return;
      }

      try (var is = getClass().getResourceAsStream("/aaguid.json")) {
        if (is != null) {
          log.info("Loading AAGUID cache from packaged classpath resource");
          JsonNode root = objectConverter.getJsonMapper().readTree(is);
          populateCacheFromJson(root);
          return;
        }
      }
      log.warn("No local aaguid.json found on disk or classpath. Static fallbacks will be used.");
    } catch (Exception e) {
      log.error("Failed to load local AAGUID cache: {}", e.getMessage());
    }
  }

  private void checkAndDownloadAaguidBlob() {
    File file = getTargetFile();
    if (shouldDownload(file)) {
      downloadAndSaveAaguidBlob(file);
    } else {
      log.info("Local AAGUID cache is up to date (downloaded in current month). Skipping fetch.");
    }
  }

  private boolean shouldDownload(File file) {
    if (file == null || !file.exists()) {
      return true;
    }
    try {
      Instant lastModifiedInstant = Instant.ofEpochMilli(file.lastModified());
      LocalDate fileDate = LocalDate.ofInstant(lastModifiedInstant, ZoneId.systemDefault());
      LocalDate currentDate = LocalDate.now();

      return fileDate.getMonth() != currentDate.getMonth() || fileDate.getYear() != currentDate.getYear();
    } catch (Exception e) {
      return true;
    }
  }

  private void downloadAndSaveAaguidBlob(File file) {
    log.info("Starting download of FIDO AAGUID JSON from {}", AAGUID_JSON_URL);
    try {
      HttpClient client = HttpClient.newBuilder()
          .connectTimeout(Duration.ofSeconds(10))
          .followRedirects(HttpClient.Redirect.NORMAL)
          .build();

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(AAGUID_JSON_URL))
          .timeout(Duration.ofSeconds(15))
          .GET()
          .build();

      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() == 200) {
        String body = response.body();

        java.nio.file.Files.writeString(file.toPath(), body, StandardCharsets.UTF_8);
        log.info("Successfully saved AAGUID cache to: {}", file.getAbsolutePath());

        JsonNode root = objectConverter.getJsonMapper().readTree(body);
        populateCacheFromJson(root);
      } else {
        log.warn("Failed to download AAGUID JSON, server status: {}", response.statusCode());
      }
    } catch (Exception e) {
      log.error("Error fetching/saving AAGUID JSON: {}", e.getMessage(), e);
    }
  }

  private void populateCacheFromJson(JsonNode root) {
    if (root == null || !root.isObject()) {
      return;
    }
    int count = 0;
    for (Map.Entry<String, JsonNode> property : root.properties()) {
      String aaguid = property.getKey();
      JsonNode valNode = property.getValue();
      if (valNode != null && valNode.isObject()) {
        JsonNode nameNode = valNode.get("name");
        if (nameNode != null && !nameNode.isNull()) {
          mdsCache.put(normalizeAaguid(aaguid), nameNode.stringValue());
          count++;
        }
      }
    }
    log.info("Successfully loaded {} AAGUID mappings into cache.", count);
  }

  private String tryDecodeAsciiAaguid(String normalizedAaguid) {
    try {
      byte[] bytes = new byte[normalizedAaguid.length() / 2];
      for (int i = 0; i < bytes.length; i++) {
        bytes[i] = (byte) Integer.parseInt(normalizedAaguid.substring(i * 2, i * 2 + 2), 16);
      }

      for (byte b : bytes) {
        if (b < 32 || b > 126) {
          return null;
        }
      }

      String decoded = new String(bytes, StandardCharsets.US_ASCII).trim();
      return decoded;
    } catch (Exception e) {
      return null;
    }
  }

  private String normalizeAaguid(String aaguid) {
    return aaguid.toLowerCase().replace("-", "");
  }

  @Override
  public String extractAaguid(String base64urlAttestationObject) {
    if (base64urlAttestationObject == null || base64urlAttestationObject.isBlank()) {
      return null;
    }

    try {
      byte[] decodedBytes = Base64UrlUtil.decode(base64urlAttestationObject);
      AttestationObject attestation = objectConverter.getCborMapper()
          .readValue(decodedBytes, AttestationObject.class);

      if (attestation.getAuthenticatorData() != null
          && attestation.getAuthenticatorData().getAttestedCredentialData() != null) {
        var aaguid = attestation.getAuthenticatorData().getAttestedCredentialData().getAaguid();
        return aaguid != null ? aaguid.toString() : null;
      }
    } catch (Exception e) {
      log.warn("Failed to parse attestation object for AAGUID extraction: {}", e.getMessage());
    }

    return null;
  }

  @Override
  public String getDeviceName(String aaguid) {
    if (aaguid == null || aaguid.isBlank()) {
      return "Security Key / Authenticator";
    }

    String normalized = normalizeAaguid(aaguid);

    String name = mdsCache.get(normalized);
    if (name != null) {
      return name;
    }

    name = STATIC_FALLBACKS.get(normalized);
    if (name != null) {
      return name;
    }

    String asciiName = tryDecodeAsciiAaguid(normalized);
    if (asciiName != null) {
      return asciiName;
    }

    return "Security Key / Authenticator";
  }
}
