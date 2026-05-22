package id.ac.pnb.siakad.shared.infrastructure.config;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import id.ac.pnb.siakad.shared.application.gateway.LoggerGateway;
import id.ac.pnb.siakad.shared.infrastructure.adapter.SimpleLoggerGateway;

@Configuration
public class SharedConfiguration {

  @Bean
  @Scope("prototype")
  public LoggerGateway loggerGateway(InjectionPoint injectionPoint) {
    var clazz = injectionPoint.getMember().getDeclaringClass();
    return new SimpleLoggerGateway(LoggerFactory.getLogger(clazz));
  }
}
