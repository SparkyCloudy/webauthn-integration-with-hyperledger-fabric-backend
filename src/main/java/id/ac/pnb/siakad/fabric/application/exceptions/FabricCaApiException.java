package id.ac.pnb.siakad.fabric.application.exceptions;

public class FabricCaApiException extends RuntimeException {
  public FabricCaApiException(String message) {
    super(message);
  }
  public FabricCaApiException(String message, Throwable cause) {
    super(message, cause);
  }
}
