package id.ac.pnb.siakad.auth.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GoogleLoginRequest {
  @NotBlank(message = "id_token is required")
  private String idToken;
}
