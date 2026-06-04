package id.ac.pnb.siakad.auth.infrastructure.adapter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.core.ResolvableType;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.SmartHttpMessageConverter;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.web.webauthn.api.PublicKeyCredential;

import jakarta.servlet.http.HttpServletRequest;

public class RequestAttributeCapturingConverter implements SmartHttpMessageConverter<Object> {

  private final SmartHttpMessageConverter<Object> delegate;

  public RequestAttributeCapturingConverter(SmartHttpMessageConverter<Object> delegate) {
    this.delegate = delegate;
  }

  @Override
  public boolean canRead(Class<?> clazz, MediaType mediaType) {
    return delegate.canRead(clazz, mediaType);
  }

  @Override
  public boolean canRead(ResolvableType type, MediaType mediaType) {
    return delegate.canRead(type, mediaType);
  }

  @Override
  public Object read(ResolvableType type, HttpInputMessage inputMessage, Map<String, Object> hints)
      throws IOException, HttpMessageNotReadableException {
    
    Object result = delegate.read(type, inputMessage, hints);
    
    if (result instanceof PublicKeyCredential<?> credential) {
      if (inputMessage instanceof ServletServerHttpRequest servletRequest) {
        HttpServletRequest request = servletRequest.getServletRequest();
        request.setAttribute("webauthn_credential_id", credential.getId());
      }
    }
    
    return result;
  }

  @Override
  public boolean canWrite(Class<?> clazz, MediaType mediaType) {
    return delegate.canWrite(clazz, mediaType);
  }

  @Override
  public boolean canWrite(ResolvableType type, Class<?> clazz, MediaType mediaType) {
    return delegate.canWrite(type, clazz, mediaType);
  }

  @Override
  public List<MediaType> getSupportedMediaTypes() {
    return delegate.getSupportedMediaTypes();
  }

  @Override
  public List<MediaType> getSupportedMediaTypes(Class<?> clazz) {
    return delegate.getSupportedMediaTypes(clazz);
  }

  @Override
  public Object read(Class<?> clazz, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
    return delegate.read(clazz, inputMessage);
  }

  @Override
  public void write(Object o, MediaType contentType, org.springframework.http.HttpOutputMessage outputMessage) throws IOException {
    delegate.write(o, contentType, outputMessage);
  }

  @Override
  public void write(Object o, ResolvableType type, MediaType contentType, org.springframework.http.HttpOutputMessage outputMessage, Map<String, Object> hints) throws IOException {
    delegate.write(o, type, contentType, outputMessage, hints);
  }
}
