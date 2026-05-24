package id.ac.pnb.siakad.shared.application.port;

public interface FabricCaGateway {
  String registerUser(String enrollmentId, String role);

  String enrollUser(String enrollmentId, String enrollmentSecret, String csrPem);
}
