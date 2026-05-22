package id.ac.pnb.siakad.user.application.exceptions;

import id.ac.pnb.siakad.shared.domain.exception.BusinessException;

public class UserNotFoundException extends BusinessException {

  public UserNotFoundException() {
    super("User with the specified identifier was not found.");
  }
}
