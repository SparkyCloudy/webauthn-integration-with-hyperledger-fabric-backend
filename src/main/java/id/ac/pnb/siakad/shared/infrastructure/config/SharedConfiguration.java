package id.ac.pnb.siakad.shared.infrastructure.config;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Scope;

import org.springframework.scheduling.annotation.EnableScheduling;

import id.ac.pnb.siakad.shared.application.UseCase;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import id.ac.pnb.siakad.shared.infrastructure.adapter.SimpleLoggerGateway;

@Configuration
@EnableScheduling
@ComponentScan(basePackages = "id.ac.pnb.siakad", useDefaultFilters = false, includeFilters = {
    @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = { UseCase.class }) })
public class SharedConfiguration {

  @Bean
  @Scope("prototype")
  public LoggerGateway loggerGateway(InjectionPoint injectionPoint) {
    var clazz = injectionPoint.getMember().getDeclaringClass();
    return new SimpleLoggerGateway(LoggerFactory.getLogger(clazz));
  }
}
