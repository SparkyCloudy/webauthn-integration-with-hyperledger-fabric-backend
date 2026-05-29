package id.ac.pnb.siakad.fabric.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import id.ac.pnb.siakad.fabric.domain.service.FabricCaRouter;

@Configuration
public class FabricConfiguration {
  
  @Bean
  public FabricCaRouter fabricCaRouter() {
    return new FabricCaRouter();
  }
}
