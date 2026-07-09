package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.util.UUID;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.application.port.AuthUserGateway;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import id.ac.pnb.siakad.user.application.port.UserUpdateGateway;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthUserGatewayAdapter implements AuthUserGateway {

  private final UserQueryGateway userJpaRepository;
  private final UserUpdateGateway userUpdateGateway;

  @Override
  public void updateProfile(UUID id, String displayName, String picture) {
    userUpdateGateway.updateProfile(id, displayName, picture);
  }
}
