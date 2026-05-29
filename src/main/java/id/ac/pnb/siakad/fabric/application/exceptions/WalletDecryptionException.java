package id.ac.pnb.siakad.fabric.application.exceptions;

public class WalletDecryptionException extends RuntimeException {
  public WalletDecryptionException(String message) {
    super(message);
  }
  public WalletDecryptionException(String message, Throwable cause) {
    super(message, cause);
  }
}
