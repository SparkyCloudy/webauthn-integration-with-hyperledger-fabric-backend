package id.ac.pnb.siakad.auth.infrastructure.adapter;

import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.web.webauthn.authentication.WebAuthnAuthenticationFilter;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WebAuthnAuthenticationFilterPostProcessor implements ObjectPostProcessor<WebAuthnAuthenticationFilter> {

  private final WebAuthnSuccessHandler webAuthnSuccessHandler;

  @Override
  public <O extends WebAuthnAuthenticationFilter> O postProcess(O filter) {
    filter.setAuthenticationSuccessHandler(webAuthnSuccessHandler);
    return filter;
  }
}
