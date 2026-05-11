package id.ac.pnb.siakad.shared.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

import io.swagger.v3.core.jackson.ModelResolver;

@Configuration
public class OpenApiConfig {

  @Bean
  public ModelResolver modelResolver() {
    ObjectMapper swaggerObjectMapper = new ObjectMapper();
    swaggerObjectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    return new ModelResolver(swaggerObjectMapper);
  }
}
