package id.ac.pnb.siakad.auth.application.port;

import java.util.UUID;

public interface AuthUserGateway {
  void updateProfile(UUID id, String displayName, String picture);
}
