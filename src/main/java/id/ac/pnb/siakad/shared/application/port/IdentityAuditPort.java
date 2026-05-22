package id.ac.pnb.siakad.shared.application.port;

public interface IdentityAuditPort {

  void record(
      String actorUserId,
      String email,
      String targetEmail,
      String targetRole,
      String action,
      String status,
      Integer attemptCount,
      String txReference);
}
