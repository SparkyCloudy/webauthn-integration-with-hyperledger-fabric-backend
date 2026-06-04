package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.lang.reflect.Field;

import org.springframework.http.converter.SmartHttpMessageConverter;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.web.webauthn.authentication.WebAuthnAuthenticationFilter;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WebAuthnAuthenticationFilterPostProcessor implements ObjectPostProcessor<WebAuthnAuthenticationFilter> {

  private final WebAuthnSuccessHandler webAuthnSuccessHandler;

  @Override
  @SuppressWarnings("unchecked")
  public <O extends WebAuthnAuthenticationFilter> O postProcess(O filter) {
    filter.setAuthenticationSuccessHandler(webAuthnSuccessHandler);
    
    try {
      Field field = WebAuthnAuthenticationFilter.class.getDeclaredField("converter");
      field.setAccessible(true);
      SmartHttpMessageConverter<Object> originalConverter = (SmartHttpMessageConverter<Object>) field.get(filter);
      
      filter.setConverter(new RequestAttributeCapturingConverter(originalConverter));
    } catch (Exception e) {
      throw new RuntimeException("Failed to wrap WebAuthnAuthenticationFilter converter", e);
    }
    
    return filter;
  }
}
