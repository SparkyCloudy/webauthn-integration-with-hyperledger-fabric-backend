package id.ac.pnb.siakad.fabric.infrastructure.security;

import java.io.File;
import java.io.StringReader;
import java.nio.file.Files;
import java.security.PrivateKey;
import java.security.Security;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.pkcs.PKCS8EncryptedPrivateKeyInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.shared.application.port.LoggerGateway;

/**
 * Loads each organization's Fabric CA registrar credential (cert + private key)
 * from disk at startup and exposes them keyed by organization id.
 *
 * <p>
 * Expected layout (one folder per org, folder name == lower-cased org id):
 *
 * <pre>
 *   {registrars-path}/
 *     jti/   { cert.pem, key.pem }
 *     bauk/  { cert.pem, key.pem }
 *     ...
 * </pre>
 *
 * <p>
 * <strong>Design Note & Security Considerations:</strong>
 * Credentials are stored in-memory using a {@link ConcurrentHashMap}. Since
 * this class is loaded at startup and subsequent operations are read-only, this
 * structure is safe and highly performant.
 * Storing private keys in JVM memory does expose them to heap inspection (e.g.
 * heap dumps). Using
 * an in-memory {@link java.security.KeyStore} provides no security benefit over
 * a map since both
 * live in the JVM heap. For production deployments with strict security
 * requirements:
 * <ul>
 * <li>Ensure files are not stored on persistent volumes (use temporary
 * in-memory mounts like tmpfs).</li>
 * <li>To completely isolate private keys from the JVM memory space, refactor
 * this class to delegate
 * signing operations to a Hardware Security Module (HSM) via SunPKCS11 or a
 * Cloud Key Management
 * Service (KMS).</li>
 * </ul>
 */
@Component
public class RegistrarCredentialStore {

  static {
    if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
      Security.addProvider(new BouncyCastleProvider());
    }
  }

  // TODO: Refactor to support Hardware Security Module (HSM) or KMS provider to
  // isolate private keys from the JVM heap
  private final Map<String, RegistrarCredential> credentials = new ConcurrentHashMap<>();
  private final LoggerGateway log;

  public RegistrarCredentialStore(
      @Value("${fabric.ca.registrars-path:config/fabric/registrars}") String basePath,
      LoggerGateway log) {
    this.log = log;
    loadAll(basePath);
  }

  private void loadAll(String basePath) {
    File base = new File(basePath);
    if (!base.isDirectory()) {
      log.warn(
          "Fabric registrar credentials directory not found at: {}. /register will fail until credentials are present.",
          base.getAbsolutePath());
      return;
    }

    File[] orgDirs = base.listFiles(File::isDirectory);
    if (orgDirs == null || orgDirs.length == 0) {
      log.warn("No registrar org folders found under: {}", base.getAbsolutePath());
      return;
    }

    for (File dir : orgDirs) {
      String org = dir.getName().toLowerCase();
      File certFile = new File(dir, "cert.pem");
      File keyFile = new File(dir, "key.pem");

      if (!certFile.exists() || !keyFile.exists()) {
        log.warn("Skipping registrar org '{}': expected both cert.pem and key.pem in {}", org, dir.getAbsolutePath());
        continue;
      }

      try {
        byte[] certPem = Files.readAllBytes(certFile.toPath());
        PrivateKey privateKey = parsePrivateKey(Files.readString(keyFile.toPath()));
        credentials.put(org, new RegistrarCredential(org, certPem, privateKey));
        log.info("Loaded Fabric CA registrar credential for organization '{}'", org);
      } catch (Exception e) {
        log.error("Failed to load registrar credential for organization '{}': {}", org, e.getMessage(), e);
      }
    }
  }

  /**
   * @throws IllegalStateException if no credential is loaded for the org (e.g.
   *                               missing files). Surfaced at register time
   *                               rather than at startup so a single missing org
   *                               doesn't block the whole application.
   */
  public RegistrarCredential get(String organizationId) {
    RegistrarCredential cred = credentials.get(organizationId.toLowerCase());
    if (cred == null) {
      throw new IllegalStateException(
          "No Fabric CA registrar credential loaded for organization '" + organizationId
              + "'. Expected cert.pem + key.pem under the registrars path in a folder named '"
              + organizationId.toLowerCase() + "'.");
    }
    return cred;
  }

  /**
   * Parses an EC private key PEM. Handles PKCS#8 ("BEGIN PRIVATE KEY") and SEC1
   * ("BEGIN EC PRIVATE KEY").
   */
  private static PrivateKey parsePrivateKey(String pem) throws Exception {
    try (PEMParser parser = new PEMParser(new StringReader(pem))) {
      Object obj = parser.readObject();
      JcaPEMKeyConverter converter = new JcaPEMKeyConverter().setProvider(BouncyCastleProvider.PROVIDER_NAME);

      if (obj instanceof PEMKeyPair keyPair) {
        // SEC1 "EC PRIVATE KEY" -> key pair
        return converter.getPrivateKey(keyPair.getPrivateKeyInfo());
      }
      if (obj instanceof org.bouncycastle.asn1.pkcs.PrivateKeyInfo privateKeyInfo) {
        // PKCS#8 "PRIVATE KEY"
        return converter.getPrivateKey(privateKeyInfo);
      }
      if (obj instanceof PKCS8EncryptedPrivateKeyInfo) {
        throw new IllegalStateException(
            "Registrar key is encrypted (PKCS#8 with passphrase); an unencrypted key is required.");
      }
      throw new IllegalStateException(
          "Unsupported registrar key PEM object: " + (obj == null ? "null/empty" : obj.getClass().getName()));
    }
  }
}
