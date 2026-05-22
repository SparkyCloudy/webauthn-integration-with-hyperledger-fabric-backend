package id.ac.pnb.siakad.admin.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AdminRegisterUserResponse(
    String status,
    String email,
    String role,
    @JsonProperty("enrollment_id") String enrollmentId,
    @JsonProperty("credential_dispatch_status") String credentialDispatchStatus,
    String message) {
}
