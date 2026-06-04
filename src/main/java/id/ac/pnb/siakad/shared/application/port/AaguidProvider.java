package id.ac.pnb.siakad.shared.application.port;

public interface AaguidProvider {
  /**
   * Extracts the AAGUID string from a base64url encoded CBOR attestation object.
   *
   * @param base64urlAttestationObject the base64url encoded CBOR bytes
   * @return the AAGUID string or null if not available or invalid
   */
  String extractAaguid(String base64urlAttestationObject);

  /**
   * Maps an AAGUID string to a human-readable device or passkey provider name.
   *
   * @param aaguid the AAGUID string (typically in UUID format)
   * @return the friendly name of the authenticator
   */
  String getDeviceName(String aaguid);
}
