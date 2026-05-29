package id.ac.pnb.siakad.fabric.infrastructure.security;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.interfaces.ECPrivateKey;
import java.util.Base64;

import org.bouncycastle.asn1.ASN1EncodableVector;
import org.bouncycastle.asn1.ASN1Integer;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.DERSequence;

/**
 * Builds the Fabric CA REST authorization token used by {@code /api/v1/register}
 * (and other registrar-authenticated endpoints).
 *
 * <p>Token format (Fabric CA "new"/gen-2 token, default since fabric-ca 1.4):
 *
 * <pre>
 *   payload = HTTPMethod + "." + b64(uri) + "." + b64(body) + "." + b64(certPEM)
 *   sig     = ECDSA-SHA256(registrarPrivateKey, payload)   // low-S normalized
 *   token   = b64(certPEM) + "." + b64(sig)
 * </pre>
 *
 * All base64 uses the standard (padded, non-URL-safe) alphabet, matching Go's
 * {@code base64.StdEncoding}. The signature MUST be low-S — Fabric's BCCSP
 * verifier rejects signatures whose S is greater than half the curve order.
 */
public final class FabricCaAuthToken {

  private FabricCaAuthToken() {
  }

  /**
   * @param certPem the registrar's enrollment certificate, raw PEM bytes
   * @param key     the registrar's EC private key
   * @param method  HTTP method, upper-case (e.g. "POST")
   * @param uri     request URI path as the server sees it (e.g. "/api/v1/register")
   * @param body    the exact request body bytes that will be sent
   */
  public static String create(byte[] certPem, PrivateKey key, String method, String uri, byte[] body) {
    Base64.Encoder enc = Base64.getEncoder();
    String b64cert = enc.encodeToString(certPem);
    String b64uri = enc.encodeToString(uri.getBytes(StandardCharsets.UTF_8));
    String b64body = enc.encodeToString(body);

    String payload = method + "." + b64uri + "." + b64body + "." + b64cert;
    byte[] signature = signLowS(key, payload.getBytes(StandardCharsets.UTF_8));

    return b64cert + "." + enc.encodeToString(signature);
  }

  private static byte[] signLowS(PrivateKey key, byte[] data) {
    if (!(key instanceof ECPrivateKey ecKey)) {
      throw new IllegalArgumentException("Fabric CA registrar key must be an EC private key, got: " + key.getAlgorithm());
    }
    try {
      Signature signer = Signature.getInstance("SHA256withECDSA");
      signer.initSign(ecKey);
      signer.update(data);
      byte[] derSig = signer.sign();

      BigInteger order = ecKey.getParams().getOrder();
      BigInteger halfOrder = order.shiftRight(1);

      ASN1Sequence seq = ASN1Sequence.getInstance(derSig);
      BigInteger r = ASN1Integer.getInstance(seq.getObjectAt(0)).getValue();
      BigInteger s = ASN1Integer.getInstance(seq.getObjectAt(1)).getValue();

      if (s.compareTo(halfOrder) > 0) {
        s = order.subtract(s); // normalize to low-S
      }

      ASN1EncodableVector v = new ASN1EncodableVector();
      v.add(new ASN1Integer(r));
      v.add(new ASN1Integer(s));
      return new DERSequence(v).getEncoded("DER");
    } catch (IOException | java.security.GeneralSecurityException e) {
      throw new IllegalStateException("Failed to create Fabric CA authorization token signature", e);
    }
  }
}
