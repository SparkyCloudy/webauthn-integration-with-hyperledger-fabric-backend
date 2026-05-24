package id.ac.pnb.siakad.auth.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EnrollmentSubmitRequest {
  @NotBlank(message = "enrollment_id is required")
  @JsonProperty("enrollment_id")
  private String enrollmentId;

  @NotBlank(message = "enrollment_secret is required")
  @JsonProperty("enrollment_secret")
  private String enrollmentSecret;
}