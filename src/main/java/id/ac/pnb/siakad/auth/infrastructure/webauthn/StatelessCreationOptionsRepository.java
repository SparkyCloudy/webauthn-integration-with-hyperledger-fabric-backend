package id.ac.pnb.siakad.auth.infrastructure.webauthn;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.webauthn.api.PublicKeyCredentialCreationOptions;
import org.springframework.security.web.webauthn.registration.PublicKeyCredentialCreationOptionsRepository;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class StatelessCreationOptionsRepository implements PublicKeyCredentialCreationOptionsRepository {

  private final Map<String, PublicKeyCredentialCreationOptions> store = new ConcurrentHashMap<>();

  @Override
  public void save(HttpServletRequest request, HttpServletResponse response, PublicKeyCredentialCreationOptions options) {
    if (options == null) {
      String userId = getUserId();
      if (userId != null) {
        store.remove(userId);
      }
      return;
    }
    String userId = getUserId();
    if (userId != null) {
      store.put(userId, options);
    }
  }

  @Override
  public PublicKeyCredentialCreationOptions load(HttpServletRequest request) {
    String userId = getUserId();
    if (userId != null) {
      return store.get(userId);
    }
    return null;
  }

  private String getUserId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof String) {
      return (String) auth.getPrincipal();
    }
    return null;
  }
}