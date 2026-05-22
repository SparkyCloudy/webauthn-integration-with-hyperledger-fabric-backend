package id.ac.pnb.siakad.shared.application.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiException {

  public BadRequestException(String message) {
    super(message, HttpStatus.BAD_REQUEST, List.of(message));
  }

  public BadRequestException(String message, List<String> errors) {
    super(message, HttpStatus.BAD_REQUEST, errors);
  }
}
