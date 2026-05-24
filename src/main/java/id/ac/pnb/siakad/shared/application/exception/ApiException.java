package id.ac.pnb.siakad.shared.application.exception;

import java.util.List;

import org.springframework.http.HttpStatusCode;

public abstract class ApiException extends RuntimeException {

  private final HttpStatusCode statusCode;
  private final List<String> errors;

  protected ApiException(String message, HttpStatusCode statusCode, List<String> errors) {
    super(message);
    this.statusCode = statusCode;
    this.errors = errors;
  }

  public HttpStatusCode statusCode() {
    return statusCode;
  }

  public List<String> errors() {
    return errors;
  }
}
