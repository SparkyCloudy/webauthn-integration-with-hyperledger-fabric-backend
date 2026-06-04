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

import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import javax.net.ssl.TrustManagerFactory;
import java.net.http.HttpClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import java.security.cert.Certificate;
import java.util.Collection;

import id.ac.pnb.siakad.fabric.infrastructure.security.FabricCaAuthToken;
import id.ac.pnb.siakad.fabric.infrastructure.security.RegistrarCredential;
import id.ac.pnb.siakad.fabric.infrastructure.security.RegistrarCredentialStore;

import id.ac.pnb.siakad.fabric.application.exceptions.FabricCaApiException;
import id.ac.pnb.siakad.fabric.application.port.FabricCaClientGateway;
import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonProperty;

@Component
public class FabricCaClientGatewayImpl implements FabricCaClientGateway {

  private static final String REGISTER_PATH = "/api/v1/register";
  private static final String ENROLL_PATH = "/api/v1/enroll";

  private final LoggerGateway log;
  private final RegistrarCredentialStore registrarCredentialStore;
  private final ObjectMapper objectMapper;
  private final RestTemplate restTemplate;

  public FabricCaClientGatewayImpl(
      LoggerGateway log,
      RegistrarCredentialStore registrarCredentialStore,
      ObjectMapper objectMapper) {
    this.log = log;
    this.registrarCredentialStore = registrarCredentialStore;
    this.objectMapper = objectMapper;
    this.restTemplate = createTlsRestTemplate(log);
  }

  private RestTemplate createTlsRestTemplate(LoggerGateway log) {
    try {
      Resource resource = new ClassPathResource("certs/fabric-ca-bundle.pem");
      if (!resource.exists()) {
        log.warn(
            "TLS Certificate bundle not found at classpath:certs/fabric-ca-bundle.pem. Falling back to default HTTP client (No custom SSL trust).");
        return new RestTemplate();
      }

      log.info(
          "Loading TLS CA certificate bundle from classpath:certs/fabric-ca-bundle.pem to secure Fabric CA HTTPS connections...");

      CertificateFactory cf = CertificateFactory.getInstance("X.509");
      Collection<? extends Certificate> certs;
      try (InputStream is = resource.getInputStream()) {
        certs = cf.generateCertificates(is);
      }

      KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
      trustStore.load(null, null);

      int index = 1;
      for (Certificate cert : certs) {
        trustStore.setCertificateEntry("fabricCa" + index, cert);
        index++;
      }
      log.info("Successfully registered {} TLS CA certificates into the secure truststore!", index - 1);

      TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
      tmf.init(trustStore);

      javax.net.ssl.SSLContext sslContext = javax.net.ssl.SSLContext.getInstance("TLS");
      sslContext.init(null, tmf.getTrustManagers(), null);

      // Disable strict hostname verification for internal Docker container names
      javax.net.ssl.SSLParameters sslParameters = new javax.net.ssl.SSLParameters();
      sslParameters.setEndpointIdentificationAlgorithm(""); // Skips HTTPS hostname check

      HttpClient httpClient = HttpClient.newBuilder()
          .sslContext(sslContext)
          .sslParameters(sslParameters)
          .build();

      JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
      return new RestTemplate(requestFactory);
    } catch (Exception e) {
      log.error("Failed to initialize secure TLS RestTemplate: {}. Falling back to default HTTP client.",
          e.getMessage(), e);
      return new RestTemplate();
    }
  }

  @Override
  public String register(FabricCaConfig config, String enrollmentId, String role, String affiliation) {
    String registerUrl = config.getCaUrl() + REGISTER_PATH;
    log.info("Sending registration request to Fabric CA: {} for ID: {}", registerUrl, enrollmentId);

    // Serialize the body once: the EXACT bytes are both signed into the auth
    // token and sent as the request body, so the server's reconstructed
    // signature payload matches byte-for-byte.
    // The Fabric identity "type" must be one the registrar is authorized for
    // (hf.Registrar.Roles = [client]). The domain role (student/lecturer/admin)
    // is NOT the Fabric identity type -- it's carried via affiliation (and can
    // later be added as an ecert attribute for on-chain ABAC).
    byte[] jsonBody;
    try {
      jsonBody = objectMapper.writeValueAsBytes(new RegisterRequest(enrollmentId, "client", affiliation));
    } catch (Exception e) {
      throw new FabricCaApiException("Failed to serialize Fabric CA register request body", e);
    }

    // Authenticate with this org's registrar identity via a signed Fabric CA token.
    RegistrarCredential registrar = registrarCredentialStore.get(config.getOrganizationId());
    String token = FabricCaAuthToken.create(
        registrar.certPem(), registrar.privateKey(), "POST", REGISTER_PATH, jsonBody);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("Authorization", token);

    HttpEntity<byte[]> request = new HttpEntity<>(jsonBody, headers);

    try {
      ResponseEntity<RegisterResponse> response = restTemplate.exchange(
          registerUrl, HttpMethod.POST, request, RegisterResponse.class);

      if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null
          && response.getBody().getResult() != null) {
        String secret = response.getBody().getResult().getSecret();
        log.info("Successfully registered ID: {} on Fabric CA.", enrollmentId);
        return secret;
      } else {
        throw new FabricCaApiException("Failed to register identity, status code: " + response.getStatusCode());
      }
    } catch (FabricCaApiException e) {
      throw e;
    } catch (Exception e) {
      log.error("Error communicating with Fabric CA during registration: {} - {}",
          e.getClass().getName(), e.getMessage(), e);
      throw new FabricCaApiException("Fabric CA connection failed: " + e.getMessage(), e);
    }
  }

  @Override
  public String enroll(FabricCaConfig config, String enrollmentId, String enrollmentSecret, String csrPem) {
    String enrollUrl = config.getCaUrl() + ENROLL_PATH;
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

      if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null
          && response.getBody().getResult() != null) {
        String signedCert = response.getBody().getResult().getCert();
        log.info("Successfully enrolled ID: {} and retrieved X.509 Certificate.", enrollmentId);
        return signedCert;
      } else {
        throw new FabricCaApiException("Failed to enroll identity, status code: " + response.getStatusCode());
      }
    } catch (Exception e) {
      log.error("Error communicating with Fabric CA during enrollment: {}", e.getMessage(), e);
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
    @JsonProperty("Cert")
    private String cert;
  }
}
