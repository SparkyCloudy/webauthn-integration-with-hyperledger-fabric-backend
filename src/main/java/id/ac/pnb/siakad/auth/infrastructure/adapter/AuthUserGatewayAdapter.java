package id.ac.pnb.siakad.auth.infrastructure.adapter;

import org.springframework.stereotype.Component;

import id.ac.pnb.siakad.auth.application.gateway.AuthUserGateway;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthUserGatewayAdapter implements AuthUserGateway {

  private final UserQueryGateway userJpaRepository;

}
