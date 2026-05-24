package id.ac.pnb.siakad.shared.api;

import java.util.List;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import id.ac.pnb.siakad.shared.api.dto.ErrorResponse;
import id.ac.pnb.siakad.shared.application.exception.ApiException;
import id.ac.pnb.siakad.shared.domain.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
    return buildErrorResponse(ex.getMessage(), ex.statusCode(), ex.errors());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
    List<String> errors = ex.getBindingResult()
        .getFieldErrors()
        .stream()
        .map(this::toValidationError)
        .toList();
    return buildErrorResponse("Request validation failed", HttpStatus.BAD_REQUEST, errors);
  }

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
    return buildErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST, List.of(ex.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
    return buildErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST, List.of(ex.getMessage()));
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
    return buildErrorResponse("Forbidden", HttpStatus.FORBIDDEN, List.of("Access denied"));
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex) {
    return buildErrorResponse("Unauthorized", HttpStatus.UNAUTHORIZED, List.of("Authentication required"));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleAllUncaughtException(Exception ex) {
    log.error("Unknown error occurred", ex);
    return buildErrorResponse("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR, List.of(ex.getMessage()));
  }

  private String toValidationError(FieldError error) {
    String message = error.getDefaultMessage();
    if (message == null || message.isBlank()) {
      return error.getField() + " is invalid";
    }
    return error.getField() + ": " + message;
  }

  private ResponseEntity<ErrorResponse> buildErrorResponse(
      String message,
      HttpStatusCode status,
      List<String> errors) {
    ErrorResponse errorResponse = new ErrorResponse(message, status.value(), errors);
    return ResponseEntity.status(status).body(errorResponse);
  }
}
