package id.ac.pnb.siakad.fabric.application.exceptions;

import java.util.List;

import org.springframework.http.HttpStatus;

import id.ac.pnb.siakad.shared.application.exception.ApiException;

/**
 * Raised when the Fabric network rejects a transaction at the chaincode/endorsement,
 * ordering or commit level (e.g. "Asset asset1 does not exist"). Mapped to HTTP 422 so
 * the client receives the actual chaincode message instead of a generic 500.
 */
public class FabricTransactionException extends ApiException {

  public FabricTransactionException(String message, List<String> errors) {
    super(message, HttpStatus.UNPROCESSABLE_ENTITY, errors);
  }
}
