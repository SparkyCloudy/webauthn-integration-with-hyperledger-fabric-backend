package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import id.ac.pnb.siakad.fabric.application.exceptions.FabricCaApiException;
import id.ac.pnb.siakad.fabric.application.port.FabricCaClientGateway;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Component
@RequiredArgsConstructor
public class FabricCaClientGatewayImpl implements FabricCaClientGateway {

  private final LoggerGateway log;
  private final RestTemplate restTemplate = new RestTemplate();

  @Override
  public String register(FabricCaConfig config, String enrollmentId, String role, String affiliation) {
    String registerUrl = config.getCaUrl() + "/api/v1/register";
    log.info("Sending registration request to Fabric CA: {} for ID: {}", registerUrl, enrollmentId);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    
    // Authenticate using the Admin/Registrar credentials via HTTP Basic Auth
    String auth = config.getRegistrarId() + ":" + config.getRegistrarSecretEncrypted();
    String base64Auth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    headers.set("Authorization", "Basic " + base64Auth);

    RegisterRequest payload = new RegisterRequest(enrollmentId, role.toLowerCase(), affiliation);
    HttpEntity<RegisterRequest> request = new HttpEntity<>(payload, headers);

    try {
      ResponseEntity<RegisterResponse> response = restTemplate.exchange(
          registerUrl, HttpMethod.POST, request, RegisterResponse.class);

      if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null && response.getBody().getResult() != null) {
        String secret = response.getBody().getResult().getSecret();
        log.info("Successfully registered ID: {} on Fabric CA.", enrollmentId);
        return secret;
      } else {
        throw new FabricCaApiException("Failed to register identity, status code: " + response.getStatusCode());
      }
    } catch (Exception e) {
      log.error("Error communicating with Fabric CA during registration: {}", e.getMessage());
      throw new FabricCaApiException("Fabric CA connection failed: " + e.getMessage(), e);
    }
  }

  @Override
  public String enroll(FabricCaConfig config, String enrollmentId, String enrollmentSecret, String csrPem) {
    String enrollUrl = config.getCaUrl() + "/api/v1/enroll";
    log.info("Sending enrollment CSR request to Fabric CA: {} for ID: {}", enrollUrl, enrollmentId);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    // Authenticate using the User's Enrollment ID and Secret via HTTP Basic Auth
    String auth = enrollmentId + ":" + enrollmentSecret;
    String base64Auth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    headers.set("Authorization", "Basic " + base64Auth);

    EnrollRequest payload = new EnrollRequest(csrPem);
    HttpEntity<EnrollRequest> request = new HttpEntity<>(payload, headers);

    try {
      ResponseEntity<EnrollResponse> response = restTemplate.exchange(
          enrollUrl, HttpMethod.POST, request, EnrollResponse.class);

      if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null && response.getBody().getResult() != null) {
        String signedCert = response.getBody().getResult().getCert();
        log.info("Successfully enrolled ID: {} and retrieved X.509 Certificate.", enrollmentId);
        return signedCert;
      } else {
        throw new FabricCaApiException("Failed to enroll identity, status code: " + response.getStatusCode());
      }
    } catch (Exception e) {
      log.error("Error communicating with Fabric CA during enrollment: {}", e.getMessage());
      throw new FabricCaApiException("Fabric CA connection failed: " + e.getMessage(), e);
    }
  }

  // --- DTO Mappings for REST Requests ---

  @Getter
  @Setter
  @AllArgsConstructor
  @NoArgsConstructor
  public static class RegisterRequest {
    private String id;
    private String type;
    private String affiliation;
  }

  @Getter
  @Setter
  public static class RegisterResponse {
    private RegisterResult result;
  }

  @Getter
  @Setter
  public static class RegisterResult {
    private String secret;
  }

  @Getter
  @Setter
  @AllArgsConstructor
  @NoArgsConstructor
  public static class EnrollRequest {
    private String certificate_request;
  }

  @Getter
  @Setter
  public static class EnrollResponse {
    private EnrollResult result;
  }

  @Getter
  @Setter
  public static class EnrollResult {
    private String cert;
  }
}
