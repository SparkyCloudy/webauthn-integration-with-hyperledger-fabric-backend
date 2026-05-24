package id.ac.pnb.siakad.user.domain;

public record UserEmail(String value) {

  private static String[] allowedEmailDomains = new String[] {
      "pnb.ac.id",
      "gmail.com",
  };

  public UserEmail {

    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Email cannot be null or blank");
    }

    boolean isValid = false;
    for (String domain : allowedEmailDomains) {
      if (value.matches("^[A-Za-z0-9._%+-]+@" + domain.replace(".", "\\.") + "$")) {
        isValid = true;
        break;
      }
    }

    if (!isValid) {
      throw new IllegalArgumentException("Email domain is not allowed or format is invalid");
    }
  }
}
