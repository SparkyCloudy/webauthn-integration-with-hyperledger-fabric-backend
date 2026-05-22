package id.ac.pnb.siakad.user.domain;

public record UserDisplayName(String value) {

  public UserDisplayName {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Display name cannot be null or blank");
    }
  }
}
