package id.ac.pnb.siakad.user.domain;

import java.time.Instant;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

  private UUID id;
  private UserEmail email;
  private UserDisplayName displayName;
  private String picture;
  private UserRole role;
  private boolean admin;
  private String enrollmentId;
  private UserEnrollmentStatus enrollmentStatus;
  private int enrollmentAttemptCount;
  private Instant enrollmentInvalidatedAt;
  private String credentialDispatchStatus;

  public void markCredentialDispatchStatus(String credentialDispatchStatus) {
    this.credentialDispatchStatus = credentialDispatchStatus;
  }

  public void markEnrollmentAccepted() {
    enrollmentStatus = UserEnrollmentStatus.PENDING_ENROLLMENT;
    enrollmentAttemptCount = 0;
    enrollmentInvalidatedAt = null;
  }

  public void registerEnrollmentAttemptFailure(int maxAttempts, Instant now) {
    enrollmentAttemptCount += 1;
    if (enrollmentAttemptCount < maxAttempts) {
      return;
    }
    enrollmentStatus = UserEnrollmentStatus.INVALIDATED;
    enrollmentInvalidatedAt = now;
  }

  public void markEnrollmentCompleted() {
    enrollmentStatus = UserEnrollmentStatus.ENROLLED;
    enrollmentAttemptCount = 0;
    enrollmentInvalidatedAt = null;
  }

  public boolean hasEnrolled() {
    return enrollmentStatus == UserEnrollmentStatus.ENROLLED;
  }

  public void updateProfile(UserDisplayName displayName, String picture) {
    this.displayName = displayName;
    this.picture = picture;
  }
}
