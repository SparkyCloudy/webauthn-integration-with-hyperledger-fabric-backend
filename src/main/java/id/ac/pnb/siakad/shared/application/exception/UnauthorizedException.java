package id.ac.pnb.siakad.shared.application.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends ApiException {

  public UnauthorizedException(String message) {
    super(message, HttpStatus.UNAUTHORIZED, List.of(message));
  }
}
