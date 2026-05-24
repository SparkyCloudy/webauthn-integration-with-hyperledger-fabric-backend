package id.ac.pnb.siakad.auth.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentSubmitResponse {
  private String status;
  
  @JsonProperty("webauthn_required")
  private boolean webauthnRequired;
  
  @JsonProperty("challenge_id")
  private String challengeId;
}