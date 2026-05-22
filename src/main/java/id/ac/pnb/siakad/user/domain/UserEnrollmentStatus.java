package id.ac.pnb.siakad.user.domain;

public enum UserEnrollmentStatus {
  NOT_ENROLLED("not_enrolled"),
  PENDING_ENROLLMENT("pending_enrollment"),
  ENROLLED("enrolled"),
  INVALIDATED("invalidated");

  private final String status;

  UserEnrollmentStatus(String status) {
    this.status = status;
  }

  public String getStatus() {
    return status;
  }
}
