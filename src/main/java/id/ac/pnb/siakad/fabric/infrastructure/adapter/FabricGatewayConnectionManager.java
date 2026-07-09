package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.io.InputStream;
import java.io.StringReader;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import org.hyperledger.fabric.client.Gateway;
import org.hyperledger.fabric.client.Hash;
import org.hyperledger.fabric.client.identity.Identities;
import org.hyperledger.fabric.client.identity.Identity;
import org.hyperledger.fabric.client.identity.X509Identity;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.fabric.infrastructure.config.FabricGatewayProperties;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import io.grpc.ChannelCredentials;
import io.grpc.Grpc;
import io.grpc.ManagedChannel;
import io.grpc.TlsChannelCredentials;
import jakarta.annotation.PostConstruct;

@Component
public class FabricGatewayConnectionManager implements DisposableBean {

  private final FabricGatewayProperties properties;
  private final LoggerGateway log;
  private final ResourceLoader resourceLoader = new DefaultResourceLoader();
  
  private ManagedChannel channel;

  public FabricGatewayConnectionManager(FabricGatewayProperties properties, LoggerGateway log) {
    this.properties = properties;
    this.log = log;
  }

  @PostConstruct
  public void init() {
    log.info("Initializing Fabric Gateway connection manager for endpoint: {}", properties.getEndpoint());
    try {
      this.channel = createGrpcChannel();
      log.info("Successfully established gRPC ManagedChannel for Fabric Gateway.");
    } catch (Exception e) {
      log.error("Failed to initialize Fabric Gateway gRPC channel: {}", e.getMessage(), e);
      throw new RuntimeException("Could not initialize Fabric Gateway connection", e);
    }
  }

  private ManagedChannel createGrpcChannel() throws Exception {
    String endpoint = properties.getEndpoint();
    String[] parts = endpoint.split(":");
    String host = parts[0];
    int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 7051;

    log.info("Loading peer TLS CA certificate from: {}", properties.getTlsCertPath());
    Resource certResource = resourceLoader.getResource(properties.getTlsCertPath());
    
    log.info("Loading client TLS certificate from: {}", properties.getClientCertPath());
    Resource clientCertResource = resourceLoader.getResource(properties.getClientCertPath());
    
    log.info("Loading client TLS private key from: {}", properties.getClientKeyPath());
    Resource clientKeyResource = resourceLoader.getResource(properties.getClientKeyPath());

    ChannelCredentials credentials;
    try (InputStream caIs = certResource.getInputStream();
         InputStream clientCertIs = clientCertResource.getInputStream();
         InputStream clientKeyIs = clientKeyResource.getInputStream()) {
         
      credentials = TlsChannelCredentials.newBuilder()
          .trustManager(caIs)
          .keyManager(clientCertIs, clientKeyIs)
          .build();
    }

    var channelBuilder = Grpc.newChannelBuilderForAddress(host, port, credentials);
    
    // Set override authority if endpoint is localhost/127.0.0.1
    if (host.equals("localhost") || host.equals("127.0.0.1")) {
      log.info("Overriding authority to peer0.org1.example.com for local TLS verification");
      channelBuilder.overrideAuthority("peer0.org1.example.com");
    } else {
      log.info("Using hostname authority: {}", host);
      channelBuilder.overrideAuthority(host);
    }

    return channelBuilder.build();
  }

  /**
   * Builds a new, transient Gateway connection sharing the ManagedChannel.
   * Note: The caller MUST close this Gateway instance after using it.
   */
  public Gateway connectGateway(String userCertPem, String mspId) {
    try {
      String normalizedCert = normalizePemCertificate(userCertPem);
      X509Certificate certificate = Identities.readX509Certificate(new StringReader(normalizedCert));
      Identity identity = new X509Identity(mspId, certificate);

      return Gateway.newInstance()
          .identity(identity)
          // Hash.NONE -> Proposal/Transaction/Commit getDigest() returns the raw
          // message (un-hashed), so the offline client can hash+sign it with
          // WebCrypto (which always applies SHA-256). Per fabric-gateway docs:
          // "off-line signing implementations that require the entire message
          // content [should specify] a NONE (or no-op) hash implementation".
          .hash(Hash.NONE)
          .connection(channel)
          // No local signer: offline signing is used for proposal, transaction
          // AND commit-status, each signed client-side via newSigned* methods.
          .connect();
    } catch (Exception e) {
      log.error("Failed to create transient Gateway connection for MSP {}: {}", mspId, e.getMessage(), e);
      throw new RuntimeException("Gateway connection failed: " + e.getMessage(), e);
    }
  }

  private String normalizePemCertificate(String certPem) {
    if (certPem == null) {
      return null;
    }
    
    String clean = certPem.trim();
    
    // If the string does not start with "-----BEGIN", it is a Base64-encoded PEM string from the Fabric CA
    if (!clean.startsWith("-----BEGIN")) {
      try {
        log.info("Certificate string does not start with -----BEGIN. Attempting Base64 decoding...");
        byte[] decodedBytes = java.util.Base64.getDecoder().decode(clean);
        clean = new String(decodedBytes, java.nio.charset.StandardCharsets.UTF_8).trim();
        log.info("Successfully decoded certificate from Base64.");
      } catch (IllegalArgumentException e) {
        log.warn("Certificate does not start with -----BEGIN but is not valid Base64: {}", e.getMessage());
      }
    }
    
    // Replace literal "\n" or "\r\n" character escapes with actual newlines
    clean = clean.replace("\\n", "\n").replace("\\r", "\r").trim();
    
    // If it's already multi-line, return it
    if (clean.contains("\n")) {
      return clean;
    }
    
    // If it's a single-line PEM, reconstruct proper 64-character PEM lines
    String header = "-----BEGIN CERTIFICATE-----";
    String footer = "-----END CERTIFICATE-----";
    
    if (clean.startsWith(header) && clean.endsWith(footer)) {
      String base64 = clean.substring(header.length(), clean.length() - footer.length()).trim();
      StringBuilder sb = new StringBuilder();
      sb.append(header).append("\n");
      for (int i = 0; i < base64.length(); i += 64) {
        int end = Math.min(i + 64, base64.length());
        sb.append(base64.substring(i, end)).append("\n");
      }
      sb.append(footer).append("\n");
      return sb.toString();
    }
    
    return clean;
  }

  @Override
  public void destroy() throws Exception {
    if (channel != null && !channel.isShutdown()) {
      log.info("Shutting down Fabric Gateway gRPC ManagedChannel...");
      channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }
  }
}
