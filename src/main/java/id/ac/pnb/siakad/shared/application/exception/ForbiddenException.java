package id.ac.pnb.siakad.shared.application.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends ApiException {

  public ForbiddenException(String message) {
    super(message, HttpStatus.FORBIDDEN, List.of(message));
  }
}
