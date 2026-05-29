package id.ac.pnb.siakad.fabric.domain.model;

public record EnrollmentId(String value) {
  
  public static EnrollmentId generate(String email, String role) {
    if (email == null || email.isBlank()) {
      throw new IllegalArgumentException("Email cannot be empty to generate Enrollment ID");
    }
    String emailPrefix = email.split("@")[0].replaceAll("[^a-zA-Z0-9]", "");
    return new EnrollmentId(role.toLowerCase() + "_" + emailPrefix);
  }
}
