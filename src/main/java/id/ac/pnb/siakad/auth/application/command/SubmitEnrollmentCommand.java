package id.ac.pnb.siakad.auth.application.command;

public record SubmitEnrollmentCommand(
    String userId,
    String enrollmentId,
    String enrollmentSecret
) {}