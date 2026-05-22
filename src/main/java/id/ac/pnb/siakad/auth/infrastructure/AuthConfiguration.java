package id.ac.pnb.siakad.auth.infrastructure;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import id.ac.pnb.siakad.auth.application.GoogleLoginUseCase;
import id.ac.pnb.siakad.auth.application.gateway.GoogleTokenGateway;
import id.ac.pnb.siakad.auth.application.gateway.JwtGateway;
import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import id.ac.pnb.siakad.shared.infrastructure.adapter.SimpleLoggerGateway;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AuthConfiguration {

  private final LoggerGateway logger;
  private final GoogleTokenGateway googleTokenGateway;
  private final UserQueryGateway userQueryGateway;
  private final JwtGateway jwtGateway;

  @Bean
  public GoogleLoginUseCase googleLoginUseCase() {
    logger.info("Initializing GoogleLoginUseCase bean");
    final var loggerGateway = new SimpleLoggerGateway(LoggerFactory.getLogger(GoogleLoginUseCase.class));
    return new GoogleLoginUseCase(loggerGateway, googleTokenGateway, userQueryGateway, jwtGateway);
  }
}
