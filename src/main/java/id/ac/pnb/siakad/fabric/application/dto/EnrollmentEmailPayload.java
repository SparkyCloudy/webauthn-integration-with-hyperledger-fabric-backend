package id.ac.pnb.siakad.fabric.application.dto;

public record EnrollmentEmailPayload(
    String email,
    String enrollmentId,
    String enrollmentSecret
) {}
