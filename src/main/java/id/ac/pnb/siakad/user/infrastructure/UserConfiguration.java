package id.ac.pnb.siakad.user.infrastructure;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import id.ac.pnb.siakad.shared.infrastructure.adapter.SimpleLoggerGateway;
import id.ac.pnb.siakad.user.application.port.UserQueryGateway;
import id.ac.pnb.siakad.user.application.usecases.PreRegisterUserUseCase;
import id.ac.pnb.siakad.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;

@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
public class UserConfiguration {

  private final LoggerGateway logger;
  private final UserQueryGateway userQueryGateway;
  private final UserRepository userRepository;

  @Bean
  public PreRegisterUserUseCase preRegisterUserUseCase() {
    logger.info("Initializing PreRegisterUserUseCase bean");
    final var loggerGateway = new SimpleLoggerGateway(LoggerFactory.getLogger(PreRegisterUserUseCase.class));
    return new PreRegisterUserUseCase(loggerGateway, userQueryGateway, userRepository);
  }
}
