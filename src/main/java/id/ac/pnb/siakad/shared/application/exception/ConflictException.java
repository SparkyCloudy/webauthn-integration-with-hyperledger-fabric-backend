package id.ac.pnb.siakad.shared.application.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class ConflictException extends ApiException {

  public ConflictException(String message) {
    super(message, HttpStatus.CONFLICT, List.of(message));
  }
}
