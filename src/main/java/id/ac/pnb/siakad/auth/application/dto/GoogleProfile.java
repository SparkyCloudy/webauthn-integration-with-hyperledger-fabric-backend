package id.ac.pnb.siakad.auth.application.dto;

public record GoogleProfile(
    String subject,
    String email,
    Boolean emailVerified,
    String name,
    String givenName,
    String familyName,
    String picture) {

  public String displayName() {
    return (givenName + " " + familyName).trim();
  }
}
