package id.ac.pnb.siakad.user.application.port;

import java.util.UUID;

public interface UserUpdateGateway {
  void updateProfile(UUID id, String displayName, String picture);
}
