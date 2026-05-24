package id.ac.pnb.siakad.user.application.exceptions;

import id.ac.pnb.siakad.shared.domain.exception.BusinessException;

public class UserRegistrationFailedException extends BusinessException {

  public UserRegistrationFailedException() {
    super("User registration failed due to an unexpected error.");
  }
}
