package id.ac.pnb.siakad.fabric.application.port;

public interface EmailSenderGateway {
  /**
   * Sends the enrollment credentials email to the user.
   *
   * @param toEmail The user's email address.
   * @param enrollmentId The Fabric CA enrollment ID.
   * @param enrollmentSecret The one-time enrollment secret/password.
   */
  void sendEnrollmentCredentials(String toEmail, String enrollmentId, String enrollmentSecret);
}
