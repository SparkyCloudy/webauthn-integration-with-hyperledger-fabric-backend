package id.ac.pnb.siakad.shared.application.port;

public interface EmailServiceGateway {
  void sendEnrollmentCredentials(String email, String enrollmentId, String enrollmentSecret);
}
