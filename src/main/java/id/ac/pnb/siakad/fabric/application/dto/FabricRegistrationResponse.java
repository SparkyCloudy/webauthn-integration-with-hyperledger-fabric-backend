package id.ac.pnb.siakad.fabric.application.dto;

import java.util.UUID;

public record FabricRegistrationResponse(
    UUID registrationId,
    String enrollmentId,
    String status
) {}
