package id.ac.pnb.siakad.fabric.infrastructure.security;

import java.security.PrivateKey;

/**
 * A Fabric CA registrar's signing material for one organization.
 *
 * @param organizationId the org this registrar belongs to (lower-cased key)
 * @param certPem        the raw PEM bytes of the registrar's enrollment
 *                       certificate (signcerts/cert.pem). Embedded verbatim in
 *                       the Fabric CA auth token, so the exact bytes matter.
 * @param privateKey     the registrar's EC private key (keystore/*_sk), used to
 *                       sign the token.
 */
public record RegistrarCredential(String organizationId, byte[] certPem, PrivateKey privateKey) {
}
