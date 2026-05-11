package id.ac.pnb.siakad.admin.api.dto;

import lombok.Data;

@Data
public class AdminRegisterRequest {
  private String nip;
  private String name;
  private String role;
}
