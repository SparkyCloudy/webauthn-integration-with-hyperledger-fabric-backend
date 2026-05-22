package id.ac.pnb.siakad.admin.application.port;

public interface FabricCaGateway {
  String registerUser(String enrollmentId, String role);
  String enrollUser(String enrollmentId, String enrollmentSecret, String csrPem);
}
