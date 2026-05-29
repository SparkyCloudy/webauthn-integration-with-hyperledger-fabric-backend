package id.ac.pnb.siakad.fabric.application.port;

import id.ac.pnb.siakad.fabric.domain.model.FabricCaConfig;

public interface FabricCaClientGateway {
  
  /**
   * Registers a new identity with the Fabric CA server.
   *
   * @param config The CA configuration to use.
   * @param enrollmentId The username to register.
   * @param role The role to assign.
   * @param affiliation The affiliation.
   * @return The generated enrollment secret.
   */
  String register(FabricCaConfig config, String enrollmentId, String role, String affiliation);

  /**
   * Enrolls a registered identity, submitting a CSR and returning the signed X.509 certificate.
   *
   * @param config The CA configuration to use.
   * @param enrollmentId The registered username.
   * @param enrollmentSecret The single-use enrollment password.
   * @param csrPem The PEM-encoded Certificate Signing Request (CSR).
   * @return The signed X.509 enrollment certificate (ECert) in PEM format.
   */
  String enroll(FabricCaConfig config, String enrollmentId, String enrollmentSecret, String csrPem);
}
