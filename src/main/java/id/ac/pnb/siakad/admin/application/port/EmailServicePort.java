package id.ac.pnb.siakad.admin.application.port;

public interface EmailServicePort {
  void sendEnrollmentCredentials(String email, String enrollmentId, String enrollmentSecret);
}
